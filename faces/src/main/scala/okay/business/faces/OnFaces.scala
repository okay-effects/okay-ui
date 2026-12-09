package okay.business.faces

import okay.business.model.*
import okay.effects.shape.Shape
import okay.effects.tagless.Program
import okay.faces.{Action, Face, Meanwhile, View}
import okay.faces.splitOne

/**
 * THE BUSINESS SCREENS ON OKAY-FACES: a program in steps (`Step`, of any kernel) as a program of okay-faces' `Face`,
 * so every face of okay-faces runs it — a terminal, a page, a window, an agent's tools, a test script. A screen is a
 * view and its buttons actions; a button's forms and table its action's parameters, each field a `Shape` that reads
 * the entry the business field's way, so a field's problem is shown at the field and the step waits again. A problem
 * the screen finds beyond its fields (a rule across them) is shown as a notice, and the screen offered again.
 */
object OnFaces:
  /** the program, as okay-faces runs it: `Terminal.console(OnFaces.program(app))` */
  def program[A](first: Step[A]): Program[A, Face] = first match
    case Step.Done(a) => okay.faces.pure[A, Face](a)
    case w: Step.Waiting[A, s] => waiting(w, Nil)
    // shown, and on at once: a face tells it and runs the rest
    case Step.Working(screen, next) =>
      okay.faces.flatMap(okay.faces.show[Face](view(screen, Nil)))(_ => program(next()))
    // a working screen with a way out: okay-faces' faces run the rest at once, no exit can be pressed meanwhile
    case Step.Leavable(screen, next, _) =>
      okay.faces.flatMap(okay.faces.show[Face](view(screen.copy(buttons = Nil), Nil)))(_ => program(next()))
    // a point passed: okay-faces' own, its state the JSON the program gave
    case Step.Marked(point, state, next) =>
      okay.faces.flatMap(okay.faces.mark[Face](point,
        okay.effects.json.Descent.parse(state).getOrElse(okay.effects.json.Json.Str(state))))(_ => program(next()))

  private def waiting[A, S](w: Step.Waiting[A, S], problems: Problems): Program[A, Face] =
    def answered(answer: Answer): Program[A, Face] = w.answer(answer) match
      case Left(ps) => waiting(w, ps)
      case Right(next) => program(next)
    w.screen.events match
      case None =>
        okay.faces.flatMap(okay.faces.offer[Answer, Face](view(w.screen, problems), actions(w.screen)))(answered)
      // AN EVENT MEANWHILE answers the screen as a button would: the step's `Meanwhile`
      case Some(events) =>
        val pressed: List[Action[Either[S, Answer]]] = actions(w.screen).map(a =>
          Action.of[a.P, Either[S, Answer]](a.name, a.label, a.params, a.doc, a.more, a.long)(p => Right(a.make(p))))
        val meanwhile = new Meanwhile[Either[S, Answer]](k => events.register(s => k(Left(s))))
        okay.faces.flatMap(okay.faces.offer[Either[S, Answer], Face](view(w.screen, problems), pressed, meanwhile)) {
          case Left(s) => program(w.resume(s))
          case Right(answer) => answered(answer)
        }

  // ---- WHAT IS SHOWN

  def view(screen: Screen[?], problems: Problems): View =
    val at = placed(screen)
    View.stack((View.heading(screen.title) :: problems.map(p => View.problem(p.message)) :::
      screen.parts.flatMap(part(_, at)))*)

  /** THE BUTTONS AT A SLOT: those that need no input and whose slot is on the screen — each with its key, a ref's */
  def placed(screen: Screen[?]): Map[String, List[(Button[?], String, Int)]] =
    def slots(ps: List[Part]): List[String] = ps.flatMap {
      case Part.Slot(n) => List(n)
      case tb: Table[r] => tb.rows.flatMap(tb.cells).collect { case Cell.Slot(n) => n }
      case Part.Section(_, inner) => slots(inner)
      case Part.Block(_, _, inner) => slots(inner)
      case _ => Nil
    }
    val there = slots(screen.parts).toSet
    val at = screen.buttons.zipWithIndex.collect {
      case (b, i) if b.needs.isEmpty && b.slot.exists(there) => (b, s"${b.slot.get}/${Action.nameOf(b.label)}", i)
    }
    // a key twice: its place added
    val keys = at.map(_._2)
    at.zipWithIndex.map { case ((b, k, i), j) => (b, if keys.indexOf(k) == j then k else s"$k-$i", i) }
      .groupBy(_._1.slot.get)

  /** a table's cell: a word too long for a narrow screen (a hash, a term, a qualified name) given places to break —
   * zero-width spaces where it reads apart (breakable) — so a cell breaks between words, and inside
   * a long word only; marked `long` when it has one */
  private def cell(text: String): View =
    // runs of spaces and of the rest, kept (no look-behind: Scala.js targets ES2015 regexes)
    val words = text.foldLeft(List.empty[String]) { (acc, c) => acc match
      case w :: rest if w.last.isWhitespace == c.isWhitespace => (w + c) :: rest
      case _                                                  => c.toString :: acc
    }.reverse
    if !words.exists(_.length > longWord) then View.text(text)
    else View.Marked("long", View.text(words.map(w => if w.length > longWord then breakable(w) else w).mkString))

  /** a word longer than this gets places to break in a table cell */
  val longWord = 10

  private val separators = "_.-'()[],:/=#"

  /** `w` with zero-width spaces where it reads apart: after a separator, before an upper-case letter after a lower-case
   * one (ScriptContext: Script, Context), and inside a run of 12 with neither (a hash) */
  def breakable(w: String): String =
    val b = StringBuilder()
    var run = 0
    w.indices.foreach { i =>
      val c = w(i)
      if i > 0 && c.isUpper && w(i - 1).isLower then { b += '\u200b'; run = 0 }
      b += c
      if separators.contains(c) then { b += '\u200b'; run = 0 }
      else { run += 1; if run >= 12 then { b += '\u200b'; run = 0 } }
    }
    b.toString

  /** the buttons at a slot, as refs under the mark `slot` — a screen's slot or a row's cell */
  private def slotted(name: String, at: Map[String, List[(Button[?], String, Int)]]): Option[View] =
    val buttons = at.getOrElse(name, Nil).map((b, key, _) =>
      View.Marked(s"button-${b.style.toString.toLowerCase}", View.Marked("button", View.Ref(key, b.label))))
    Option.when(buttons.nonEmpty)(View.Marked("slot", View.Group(None, buttons.toVector)))

  private def part(p: Part, at: Map[String, List[(Button[?], String, Int)]]): List[View] = p match
    case Part.Text(s) => List(View.text(s))
    case Part.Notice(Level.Info, s) => List(View.info(s))
    case Part.Notice(Level.Warning, s) => List(View.warning(s))
    case Part.Notice(Level.Problem, s) => List(View.problem(s))
    case Part.Details(rows) => List(View.Fields(rows.map((l, c) => l -> View.text(c.text)).toVector))
    case Part.Section(title, parts) => List(View.Group(Some(title), parts.flatMap(part(_, at)).toVector))
    case Part.Block(mark, title, parts) =>
      List(View.Marked(mark, View.Group(title, parts.flatMap(part(_, at)).toVector)))
    case Part.Slot(name) => slotted(name, at).toList
    // TEXT AS WRITTEN: a group of lines under the mark `code`, each line marked `code-line` (`code-line-current`); the
    // skin keeps their spaces and sets them in its monospace, a face of text shows them as they are
    case Part.Code(lines, current, title) => List(View.Marked("code", View.Group(title, lines.zipWithIndex.map((l, i) =>
        View.Marked(if current(i) then "code-line-current" else "code-line", View.Text(l))).toVector)))
    // A CHART: a picture of lines (`View.Picture.Line`, one a series, the marks `series-0`… by order; the grid `series-grid`)
    // and beneath it each series by name with its last value, under `series-key-<i>` — so a face with no pictures still
    // shows the numbers
    case Part.Series(title, unit, max, lines) =>
      def num(d: Double) = if math.abs(d) >= 100 || d == d.floor then f"$d%.0f" else if math.abs(d) >= 10 then f"$d%.1f" else f"$d%.2f"
      val all = lines.flatMap(_._2)
      val top = if max > 0 then max else math.max(all.map(_._2).maxOption.getOrElse(0.0) * 1.1, 1e-9)
      val (t0, t1) = (all.map(_._1).minOption.getOrElse(0.0), all.map(_._1).maxOption.getOrElse(1.0))
      val (x0, x1, y0, y1) = (34.0, 316.0, 112.0, 8.0) // the plot's left, right, bottom (value 0), top (value top)
      def px(t: Double) = if t1 == t0 then x1 else x0 + (x1 - x0) * (t - t0) / (t1 - t0)
      def py(v: Double) = y0 + (y1 - y0) * math.max(0.0, math.min(v, top)) / top
      val grid = Vector(0.0, 0.5, 1.0).flatMap { f =>
        val y = py(top * f)
        Vector[View.Picture.Shape](View.Picture.Line(Vector(x0 -> y, x1 -> y), "series-grid", ""),
          View.Picture.Label(x0 - 4, y - 2, num(top * f), "end")) }
      val drawn = lines.zipWithIndex.collect { case ((name, ps), i) if ps.size > 1 =>
        View.Picture.Line(ps.sortBy(_._1).map((t, v) => px(t) -> py(v)), s"series-${i % 6}", name): View.Picture.Shape }
      val last = lines.map((name, ps) => name -> ps.sortBy(_._1).lastOption.map(_._2))
      val words = title.fold("")(_ + ": ") + last.map((n, v) => s"$n ${v.fold("-")(num)}$unit").mkString(", ")
      val keys = last.zipWithIndex.map { case ((n, v), i) =>
        View.Marked(s"series-key-${i % 6}", View.Text(s"▬ $n: ${v.fold("-")(num)}$unit")): View }
      List(View.Marked("series", View.Group(title, Vector(
        View.Picture(320, 120, (grid ++ drawn).toVector, words)) ++ keys)))
    // A TREE: each node under the mark `tree-node` (`tree-node-open`, `-current` added), its key a mark of its own
    // (`tree-key-<key>`) a page reads to keep what was opened; its label, then its children under `tree-children`
    case Part.Tree(title, roots) =>
      def node(n: Part.TreeNode): View =
        val state = (if n.open then "tree-node-open" else "tree-node") + (if n.current then "-current" else "")
        val label = View.Marked(if n.children.isEmpty then "tree-leaf" else "tree-label", View.Text(n.label))
        View.Marked(state, View.Marked(s"tree-key-${n.key}", View.Group(None,
          if n.children.isEmpty then Vector(label)
          else Vector(label, View.Marked("tree-children", View.Group(None, n.children.map(node).toVector))))))
      List(View.Marked("tree", View.Group(title, roots.map(node).toVector)))
    case Part.Link(label, url) => List(View.Link(label, url))
    case Part.Qr(text, alt) => List(View.qr(text, alt))
    // A PICTURE, as data on both sides: okay-faces' View.Picture
    case Part.Picture(w, h, shapes, text) => List(View.Picture(w, h, shapes.toVector.map {
        case Part.Shape.Box(x, y, bw, bh, m, t) => View.Picture.Box(x, y, bw, bh, m, t)
        case Part.Shape.Band(x0, y0, x1, y1, th, m, t) => View.Picture.Band(x0, y0, x1, y1, th, m, t)
        case Part.Shape.Label(x, y, t, a) => View.Picture.Label(x, y, t, a)
      }, text))
    case t: Table[r] =>
      if t.rows.isEmpty then List(View.text(t.empty))
      else List(View.Table(t.columns.map(_.title).toVector, t.rows.map(r => t.cells(r).map {
          case Cell.Slot(name) => slotted(name, at).getOrElse(View.text(""))
          case c => cell(c.text)
        }.toVector).toVector))
    // a form is its button's parameters: shown where the face asks for them
    case _: Form[?] => Nil

  // ---- WHAT CAN BE DONE

  def actions(screen: Screen[?]): List[Action[Answer]] =
    val at = placed(screen).values.flatten.toList
    val atIndex = at.map(_._3).toSet
    // names among the bar's buttons alone, a second of a name `-2`: the same names however many buttons stand at
    // slots — a face keeps the page when only those change
    val inBar = screen.buttons.zipWithIndex.filterNot((_, i) => atIndex(i))
    val names = inBar.map((b, _) => Action.nameOf(b.label))
    val unique = names.zipWithIndex.map((n, j) =>
      val seen = names.take(j).count(_ == n)
      if seen == 0 then n else s"$n-${seen + 1}")
    val bar = inBar.zip(unique).map {
      case ((b, i), name) =>
        if b.needs.isEmpty then Action.plain[Answer](name, b.label)(Answer(i))
        else Action[Answer, Answer](name, b.label, params(screen, i, b))(a => a).withMore(held(screen, b)*)
          .withLong(long(screen, b)*)
    }
    // the buttons at slots: refs, chosen by their keys
    val keys = at.map((_, key, i) => key -> i).toMap
    // the key a text, checked here: the action the same however many buttons stand at slots — so a face may keep the
    // page when a screen follows with more (okay-faces: the same actions, the view changed in place)
    val key = Shape.Field[String]("key", Shape.text.refine(k =>
      if keys.contains(k) then Right(k) else Left(s"no button $k here"))(identity), Some("Button"))
    val ref = Option.when(at.nonEmpty)(Action[String, Answer]("ref", "Press",
      Shape.fields[String](List(key))(vs => vs.head.asInstanceOf[String])(k => List(k)))(k => Answer(keys(k))))
    bar ++ ref.toList

  /** the parameters of a button that are long text (`Kind.LongText`): text areas where a face can */
  private def long(screen: Screen[?], b: Button[?]): List[String] =
    val several = b.needs.size > 1
    b.needs.flatMap {
      case f: Form[?] =>
        val i = screen.input(f)
        f.fields.filter(f =>
          f.kind == Kind.LongText || f.kind.isInstanceOf[Kind.File] || f.kind.isInstanceOf[Kind.Files])
          .map(field => if several then s"$i-${field.key}" else field.key)
      case _ => Nil
    }

  /** THE FILE FIELDS OF A SCREEN, as a face names their controls: each its parameter's name and what it accepts; a
   * page puts a chooser and a drop beside each (`okay.business.laminar.FilePicking`) */
  def files(screen: Screen[?]): List[(String, String)] =
    screen.buttons.flatMap { b =>
      val several = b.needs.size > 1
      b.needs.flatMap {
        case f: Form[?] =>
          val i = screen.input(f)
          f.fields.collect { case field if field.kind.isInstanceOf[Kind.File] =>
            (if several then s"$i-${field.key}" else field.key) -> field.kind.asInstanceOf[Kind.File].accept
          }
        case _ => Nil
      }
    }.distinct

  /** THE MANY-FILE FIELDS OF A SCREEN (spec, "Many files"), named as `files` names a file's: each its parameter's name
   * and the endings a folder's files are read by */
  def bundles(screen: Screen[?]): List[(String, String)] =
    screen.buttons.flatMap { b =>
      val several = b.needs.size > 1
      b.needs.flatMap {
        case f: Form[?] =>
          val i = screen.input(f)
          f.fields.collect { case field if field.kind.isInstanceOf[Kind.Files] =>
            (if several then s"$i-${field.key}" else field.key) -> field.kind.asInstanceOf[Kind.Files].accept
          }
        case _ => Nil
      }
    }.distinct

  /** the parameters of a button its forms hold back (`Field.more`): drawn under "Options" where a face can */
  private def held(screen: Screen[?], b: Button[?]): List[String] =
    val several = b.needs.size > 1
    b.needs.flatMap {
      case f: Form[?] =>
        val i = screen.input(f)
        f.fields.filter(_.held).map(field => if several then s"$i-${field.key}" else field.key)
      case _ => Nil
    }

  /** a button's parameters: its forms' fields and its tables' rows, read into its `Answer` */
  private def params(screen: Screen[?], button: Int, b: Button[?]): Shape[Answer] =
    val several = b.needs.size > 1
    // each parameter: its shape's field, where its value goes in the answer, and where it is in one
    final case class Param(field: Shape.Field[?], put: (Answer, Any) => Answer, get: Answer => Any)
    val ps: List[Param] = b.needs.flatMap { p =>
      val i = screen.input(p)
      p match
        case f: Form[?] => f.fields.map { field =>
            val name = if several then s"$i-${field.key}" else field.key
            Param(shapeOf(field, name), (a, v) => a.copy(entries = a.entries + ((i, field.key) -> v.asInstanceOf[Entry])),
              a => a.entries.getOrElse((i, field.key), field.initial))
          }
        case t: Table[r] =>
          val texts = t.rows.map(r => t.cells(r).map(_.text).filter(_.nonEmpty).mkString(" | "))
          val labels = texts.zipWithIndex.map((s, j) => if texts.indexOf(s) == j then s else s"$s (${j + 1})")
          val name = if several then s"$i-row" else "row"
          List(Param(Shape.Field[String](name, Shape.choice(labels.zip(t.rows.map(t.key))*), Some("Row")),
            (a, v) => a.copy(selected = a.selected + (i -> v.asInstanceOf[String])),
            a => a.selected.getOrElse(i, "")))
        case _ => Nil
    }
    Shape.fields[Answer](ps.map(_.field))(vs => ps.zip(vs).foldLeft(Answer(button)) { case (a, (p, v)) => p.put(a, v) })(
      a => ps.map(_.get(a)))

  /** a business field as a shape: its widget by its kind, read the field's way — required, rules and all */
  def shapeOf[A](field: Field[A], name: String): Shape.Field[Entry] =
    val checked: Entry => Either[String, Entry] = e => field.read(e).map(_ => e)
    val base: Shape[Entry] = field.kind match
      case Kind.Text | Kind.LongText | Kind.Secret | Kind.File(_) | Kind.Files(_) =>
        Shape.text.refine(s => checked(Entry.Text(s)))(_.text)
      case Kind.Whole | Kind.Decimal | Kind.Money(_) =>
        Shape.number.refine(n => checked(Entry.Number(n))) {
          case Entry.Number(n) => n
          case e => scala.util.Try(BigDecimal(e.text)).getOrElse(BigDecimal(0))
        }
      case Kind.Date =>
        Shape.date.refine(d => checked(Entry.Date(Day(d.year, d.month, d.day)))) {
          case Entry.Date(d) => okay.effects.shape.Day(d.year, d.month, d.day)
          case e => Day.parse(e.text).fold(_ => okay.effects.shape.Day(1970, 1, 1),
              d => okay.effects.shape.Day(d.year, d.month, d.day))
        }
      case Kind.Flag => Shape.bool.refine(b => checked(Entry.Flag(b))) {
          case Entry.Flag(b) => b
          case _ => false
        }
      case Kind.Choice(options) =>
        Shape.choice(options.map((k, l) => (l, k))*).refine(k => checked(Entry.Pick(k)))(_.text)
    val shape =
      if field.required then base
      else base.optional.map(_.getOrElse(Entry.Blank))(e => if e.isBlank then None else Some(e))
    Shape.Field[Entry](name, shape, Some(field.label), field.hint,
      secret = field.kind == Kind.Secret, default = Option(field.initial).filterNot(_.isBlank))
