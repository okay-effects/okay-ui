package okay.business.faces

import okay.business.model.*
import okay.faces.View

/** A CHART ON A SCREEN: lines in a picture, each series named with its last value, the skin's colours by order */
class SeriesSuite extends munit.FunSuite:
  private def chart(v: View): List[View] = v match
    case m @ View.Marked("series", _) => List(m)
    case View.Group(_, cs) => cs.toList.flatMap(chart)
    case View.Marked(_, x) => chart(x)
    case _ => Nil

  private val cpu = Vector(0.0 -> 10.0, 3000.0 -> 50.0, 6000.0 -> 30.0)
  private val gpu = Vector(0.0 -> 0.0, 3000.0 -> 100.0, 6000.0 -> 60.0)

  test("a chart: a picture of one line a series on a grid, the series listed with their last values") {
    val screen = Screen[Unit]("Monitor")(Part.series("CPU and GPU", "%", 100)("cpu" -> cpu, "gpu" -> gpu))(Button("OK")(()))
    chart(OnFaces.view(screen, Nil)) match
      case List(View.Marked(_, View.Group(Some("CPU and GPU"), View.Picture(w, h, shapes, words) +: keys))) =>
        assertEquals((w, h), (320, 120))
        val lines = shapes.collect { case l: View.Picture.Line => l }
        assertEquals(lines.map(_.mark), Vector("series-grid", "series-grid", "series-grid", "series-0", "series-1"))
        // the top of the scale fixed at 100: gpu's 100 is the plot's top (y 8), cpu's 10 near the bottom (112 - 10.4)
        val gpuLine = lines.last
        assertEquals(gpuLine.points.map(_._2), Vector(112.0, 8.0, 112.0 - 104.0 * 0.6))
        assertEqualsDouble(lines(3).points.head._2, 112.0 - 10.4, 1e-9)
        assertEquals(words, "CPU and GPU: cpu 30%, gpu 60%")
        assertEquals(keys.toList, List(View.Marked("series-key-0", View.Text("▬ cpu: 30%")),
          View.Marked("series-key-1", View.Text("▬ gpu: 60%"))))
      case other => fail(s"not a chart: $other")
  }

  test("no points, one point, and the scale from the data") {
    val none = OnFaces.view(Screen[Unit]("M")(Part.series("T")("a" -> Vector.empty))(Button("OK")(())), Nil)
    assert(chart(none).nonEmpty)
    val one = OnFaces.view(Screen[Unit]("M")(Part.series("T")("a" -> Vector(5.0 -> 2.0)))(Button("OK")(())), Nil)
    val View.Picture(_, _, shapes, words) = chart(one).head match
      case View.Marked(_, View.Group(_, v +: _)) => v: @unchecked
      case _ => fail("shape")
    assert(!shapes.exists { case l: View.Picture.Line => l.mark == "series-0"; case _ => false }, "one point: no line")
    assertEquals(words, "T: a 2")
  }

  test("the skin dresses the series by order") {
    val css = Skin.calm().css
    assert(css.contains(".okay-mark-series-0") && css.contains(".okay-mark-series-grid"))
  }
