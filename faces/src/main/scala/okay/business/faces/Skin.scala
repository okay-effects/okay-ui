package okay.business.faces

import okay.faces.{Color, Look, Theme}

/** light or dark: the system's choice, or one of the two always */
enum Scheme:
  case Auto, Light, Dark

/**
 * HOW A PAGE LOOKS, okay-ui's own (specs/business.md, "How a page looks"): okay-faces' `Look` — the tokens and
 * per-part rules every face reads, and its words — and `css`, a stylesheet over okay-faces' classes for what tokens
 * cannot say: cards, radii, shadows, a grid of fields, a dark scheme. Nothing in it is content. A page puts `css`
 * into its document (`Page.install` in module `ui`); its rules are under `body` so they win over the face's own
 * stylesheet, which the face puts into the page after it.
 */
final case class Skin(look: Look, css: String)

object Skin:
  /** the stylesheet's rules, in the tokens only: one text for every accent and scheme */
  private val rules: String =
    """html, body { background: var(--okay-bg); margin: 0; min-height: 100%; }
      |/* a phone shows the page at its own width: no word too long for it (an identifier, a hash), no text inflated */
      |html { -webkit-text-size-adjust: 100%; text-size-adjust: 100%; }
      |body .okay-text { overflow-wrap: anywhere; }
      |body { display: flex; flex-direction: column; min-height: 100vh; }
      |body > #app { flex: 1; }
      |
      |/* the page's frame: a bar with the application's name, a line at the foot */
      |body > header { background: var(--ui-deep); color: #ffffff; }
      |body > header .bar, body > footer .bar { max-width: var(--okay-measure); margin: 0 auto; padding: 14px 16px;
      |  box-sizing: border-box; font: 15px/1.4 var(--okay-font); display: flex; align-items: baseline; gap: 12px; }
      |body > header .brand { font-weight: 800; font-size: 18px; color: #ffffff; text-decoration: none; }
      |body > header .tag { color: rgba(255, 255, 255, 0.7); }
      |body > footer { border-top: 1px solid var(--okay-border); color: var(--okay-muted); }
      |body > footer .bar { padding: 18px 16px 32px; font-size: 14px; display: block; }
      |body > footer a { color: var(--okay-accent); font-weight: 600; }
      |
      |/* the screen */
      |body .okay-face { padding: 32px 16px 48px; gap: 20px; }
      |body .okay-face > div { display: flex; flex-direction: column; gap: 20px; }
      |body .okay-heading-1 { font-size: 2em; letter-spacing: -0.02em; line-height: 1.2; }
      |body .okay-heading-1 + .okay-text { color: var(--okay-muted); font-size: 1.1em; }
      |body .okay-group { gap: 12px; }
      |body .okay-group-title { text-transform: uppercase; letter-spacing: 0.08em; font-size: 0.78em;
      |  margin-top: 12px; }
      |body .okay-link, body .okay-ref { color: var(--okay-accent); font-weight: 600; }
      |/* a wide screen for tables, charts and tiles; a paragraph kept to a line one reads easily */
      |body .okay-face p.okay-text, body .okay-face .okay-notice { max-width: 78ch; }
      |body .okay-table p.okay-text { max-width: none; }
      |
      |/* a screen's sections: cards, so that one step ends where the next begins */
      |body .okay-view > .okay-group > section.okay-group:has(> .okay-group-title) { background: var(--okay-surface);
      |  border: 1px solid var(--okay-border); border-radius: 14px; box-shadow: var(--ui-shadow); padding: 16px 20px; }
      |body .okay-view > .okay-group > section.okay-group > .okay-group-title:first-child { margin-top: 0; }
      |body .okay-view > .okay-group > section.okay-group dl.okay-fields > .okay-pair { background: var(--ui-soft); }
      |
      |/* a label and its value: tiles — the label small above, the value large; as many in a row as fit */
      |body dl.okay-fields { display: grid; grid-template-columns: repeat(auto-fill, minmax(190px, 1fr)); gap: 10px;
      |  margin: 0; }
      |body dl.okay-fields > .okay-pair { background: var(--okay-surface); border: 1px solid var(--okay-border);
      |  border-radius: 10px; padding: 10px 12px; min-width: 0; }
      |body dl.okay-fields > .okay-pair > dt { font-size: 0.72em; }
      |body dl.okay-fields > .okay-pair > dd { margin: 4px 0 0; padding: 0; font-size: 1.15em; font-weight: 700;
      |  font-variant-numeric: tabular-nums; overflow-wrap: break-word; }
      |
      |/* help: a round "?" in its card's corner; the explanation opens in place, under the card's title */
      |body .okay-group:has(> details.okay-mark-help), body .okay-face > div:has(> details.okay-mark-help) {
      |  position: relative; }
      |body details.okay-mark-help > summary { list-style: none; cursor: pointer; display: inline-flex;
      |  align-items: center; justify-content: center; width: 26px; height: 26px; border-radius: 50%;
      |  border: 1.5px solid var(--okay-accent); color: var(--okay-accent); font-weight: 700; font-size: 0.9em;
      |  background: var(--okay-surface); user-select: none; }
      |body details.okay-mark-help > summary::-webkit-details-marker { display: none; }
      |/* a title beside a "?" leaves it room */
      |body .okay-group:has(> details.okay-mark-help) > .okay-group-title { padding-right: 36px; }
      |body .okay-group > details.okay-mark-help > summary, body .okay-face > div > details.okay-mark-help > summary {
      |  position: absolute; top: -6px; right: 0; }
      |body .okay-view > .okay-group > section.okay-group > details.okay-mark-help > summary { top: 10px; right: 14px; }
      |body details.okay-mark-help[open] > summary { background: var(--okay-accent); color: #ffffff; }
      |body .okay-group > details.okay-mark-help:not([open]) { margin-bottom: -12px; }
      |body details.okay-mark-help > summary:focus-visible {
      |  outline: 3px solid color-mix(in srgb, var(--okay-accent) 30%, transparent); outline-offset: 2px; }
      |body .okay-help-body { background: color-mix(in srgb, var(--okay-accent) 6%, var(--okay-surface));
      |  border-left: 3px solid var(--okay-accent); border-radius: 8px; padding: 12px 16px; margin-top: 4px;
      |  max-width: calc(78ch + 32px);
      |  display: flex; flex-direction: column; gap: 8px; }
      |body .okay-help-body > .okay-group-title { margin-top: 0; color: var(--okay-accent); }
      |
      |/* actions: filled for going on, outlined for going back */
      |body .okay-actions { gap: 12px; }
      |body .okay-action { border-radius: 10px; padding: 11px 20px; transition: filter 0.12s, transform 0.06s;
      |  box-shadow: 0 1px 2px rgba(20, 24, 40, 0.12); color: #ffffff; }
      |body .okay-action:hover { filter: brightness(1.1); }
      |body .okay-action:active { transform: translateY(1px); }
      |body .okay-action:focus-visible, body .okay-form input:focus, body .okay-form select:focus,
      |body .okay-form textarea:focus {
      |  outline: 3px solid color-mix(in srgb, var(--okay-accent) 30%, transparent); outline-offset: 1px; }
      |body .okay-action:is([data-action="back"], [data-action="cancel"], [data-action="ok"]) {
      |  background: var(--okay-surface); color: var(--okay-fg); border: 1px solid var(--okay-border); }
      |body .okay-action:is([data-action="back"], [data-action="cancel"], [data-action="ok"]):hover {
      |  border-color: var(--okay-accent); filter: none; }
      |
      |/* forms: a card, the fields two by two on a wide screen */
      |body .okay-actions > .okay-form { flex: 1 1 100%; }
      |body .okay-form { background: var(--okay-surface); border: 1px solid var(--okay-border); border-radius: 14px;
      |  box-shadow: var(--ui-shadow); padding: 24px; gap: 18px; }
      |body .okay-form fieldset { border: 0; margin: 0; padding: 0; display: grid;
      |  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 16px 20px; }
      |body .okay-field { align-items: stretch; gap: 6px; }
      |body .okay-label { font-size: 0.8em; color: var(--okay-muted); text-transform: uppercase;
      |  letter-spacing: 0.06em; }
      |body .okay-form input, body .okay-form select, body .okay-form textarea { font: 16px/1.3 var(--okay-font);
      |  padding: 10px 12px; width: 100%;
      |  box-sizing: border-box; border: 1px solid var(--okay-border); border-radius: 10px; background: var(--okay-bg);
      |  color: var(--okay-fg); }
      |body .okay-form input:focus, body .okay-form select:focus, body .okay-form textarea:focus {
      |  border-color: var(--okay-accent); }
      |/* a long text: room for a few lines empty, then it grows with what is in it (to most of the screen, then it
      | * scrolls), and can be pulled taller */
      |body .okay-form textarea { min-height: 7.5em; max-height: 75vh; resize: vertical; field-sizing: content; }
      |body .okay-form > .okay-action { align-self: flex-start; min-width: 160px; }
      |/* the fields held back: Options, a row of its own at the end, its fields as the others when opened */
      |body .okay-form fieldset > .okay-more { grid-column: 1 / -1; }
      |body .okay-more > summary { cursor: pointer; width: fit-content; color: var(--okay-accent); font-weight: 600;
      |  font-size: 0.9em; }
      |body .okay-more > .okay-field { margin-top: 14px; }
      |body .okay-more::details-content { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
      |  column-gap: 20px; }
      |body .okay-doc { font-size: 0.85em; }
      |body .okay-problems { font-weight: 600; }
      |
      |/* tables and notices: cards */
      |body .okay-table { background: var(--okay-surface); border-collapse: separate; border-spacing: 0; width: 100%;
      |  border: 1px solid var(--okay-border); border-radius: 12px; overflow: hidden; box-shadow: var(--ui-shadow); }
      |body .okay-table th { background: var(--ui-soft); text-align: left; font-size: 0.8em;
      |  text-transform: uppercase;
      |  letter-spacing: 0.05em; color: var(--okay-muted); }
      |body .okay-table th, body .okay-table td { border: 0; border-bottom: 1px solid var(--okay-border);
      |  padding: 11px 14px; }
      |body .okay-table tbody tr:last-child td { border-bottom: 0; }
      |body .okay-table tbody tr:hover td { background: color-mix(in srgb, var(--okay-accent) 5%, transparent); }
      |/* a cell breaks between words; a word too long for a phone has places to break of its own (OnFaces puts them
      | * in) */
      |body .okay-table td, body .okay-table td .okay-text { overflow-wrap: break-word; }
      |/* a row's buttons (Column.slot): side by side, wrapping between buttons, never inside a label */
      |body .okay-table td .okay-mark-slot .okay-ref { white-space: nowrap; overflow-wrap: normal; }
      |body .okay-table td .okay-mark-slot > .okay-group { gap: 6px; }
      |/* a row's buttons compact */
      |body .okay-table td .okay-mark-button > .okay-ref { min-height: 34px; padding: 6px 12px; font-size: 0.92em; }
      |body .okay-table td:has(.okay-mark-slot) { padding-left: 6px; padding-right: 10px; }
      |body .okay-notice-info, body .okay-told, body .okay-datum { border-radius: 10px;
      |  border: 1px solid var(--okay-border); }
      |body .okay-notice-warning, body .okay-notice-problem { border-radius: 10px; }
      |
      |@media (max-width: 640px) {
      |  body .okay-face { padding: 20px 16px 36px; }
      |  body .okay-heading-1 { font-size: 1.6em; }
      |  body .okay-actions > .okay-action { flex: 1 1 auto; }
      |  body dl.okay-fields { grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 8px; }
      |  body .okay-view > .okay-group > section.okay-group:has(> .okay-group-title) { padding: 12px; }
      |  body .okay-view > .okay-group > section.okay-group > details.okay-mark-help > summary { top: 8px; right: 8px; }
      |  /* a table on a phone: less room around its cells, more for what is in them */
      |  body .okay-table th, body .okay-table td { padding: 9px 8px; }
      |  /* a table wider than the screen scrolls by itself, not the page (okay-invest's result and tax tables were
      |     508 and 603 px on a 390 px phone); a cell's text still wraps */
      |  body table.okay-table { display: block; max-width: 100%; overflow-x: auto; -webkit-overflow-scrolling: touch; }
      |  /* a deep tree and a long text on a phone: a smaller step in, a pane that scrolls, not a page that grows */
      |  body .okay-mark-tree-children { padding-left: 0.6em !important; }
      |  body .okay-mark-tree > .okay-group, body .okay-mark-code > .okay-group { max-height: 70vh; overflow: auto; }
      |}
      |@media (prefers-reduced-motion: reduce) { body .okay-action { transition: none; } }
      |
      |/* buttons at a slot (button.at): in a row where the screen puts them, drawn as buttons */
      |body .okay-mark-slot > .okay-group { display: flex; flex-direction: row; flex-wrap: wrap; gap: 8px; }
      |body .okay-mark-button > .okay-ref { display: inline-flex; align-items: center; justify-content: center;
      |  min-height: 40px; padding: 8px 16px; border-radius: 10px; text-decoration: none; font-weight: 600;
      |  border: 1px solid var(--okay-border); background: var(--okay-surface); color: var(--okay-fg); }
      |body .okay-mark-button-primary > .okay-mark-button > .okay-ref { background: var(--okay-accent);
      |  border-color: var(--okay-accent); color: #ffffff; }
      |body .okay-mark-button-danger > .okay-mark-button > .okay-ref { color: var(--okay-problem); }
      |/* a tree (Part.tree): nodes open and close by a click on their label; closed, their children hidden */
      |body .okay-mark-tree { display: block; }
      |body .okay-mark-tree > .okay-group { font-family: var(--okay-mono); font-size: 0.85em; line-height: 1.5;
      |  background: var(--okay-surface); border: 1px solid var(--okay-border); border-radius: 10px;
      |  padding: 10px 14px; overflow-x: auto; }
      |body .okay-mark-tree .okay-mark, body .okay-mark-tree > .okay-group .okay-group { display: block; margin: 0;
      |  padding: 0; border: 0; background: none; box-shadow: none; }
      |body .okay-mark-tree .okay-text { margin: 0; white-space: pre; font-family: inherit; }
      |body .okay-mark-tree-children { padding-left: 1.4em !important; border-left: 1px dotted var(--okay-border); }
      |body .okay-mark-tree-node > .okay-mark > .okay-group > .okay-mark-tree-children,
      |body .okay-mark-tree-node-current > .okay-mark > .okay-group > .okay-mark-tree-children { display: none; }
      |body .okay-mark-tree-label > .okay-text { cursor: pointer; }
      |body .okay-mark-tree-label > .okay-text::before { content: "▸ "; color: var(--okay-muted); }
      |body .okay-mark-tree-node-open > .okay-mark > .okay-group > .okay-mark-tree-label > .okay-text::before,
      |body .okay-mark-tree-node-open-current > .okay-mark > .okay-group > .okay-mark-tree-label > .okay-text::before {
      |  content: "▾ "; }
      |body .okay-mark-tree-leaf > .okay-text::before { content: "  "; }
      |body .okay-mark-tree-node-current > .okay-mark > .okay-group > .okay-mark > .okay-text,
      |body .okay-mark-tree-node-open-current > .okay-mark > .okay-group > .okay-mark > .okay-text {
      |  background: color-mix(in srgb, var(--okay-accent) 16%, transparent);
      |  box-shadow: inset 3px 0 0 var(--okay-accent); }
      |/* a file field (Field.file): its chooser under the text area, the area a drop target */
      |body label.okay-file { display: inline-flex; align-items: center; gap: 8px; margin: 6px 8px 0 0; padding: 6px 12px;
      |  color: var(--okay-accent); font-weight: 600; cursor: pointer; border: 1px solid var(--okay-border);
      |  border-radius: 10px; background: var(--okay-surface); position: relative; }
      |/* the native input is there for the click and the files, not for the eye: its own words ("Choose Files",
      |   "No file chosen") say the wrong thing for a folder */
      |body label.okay-file input[type="file"] { position: absolute; width: 1px; height: 1px; opacity: 0;
      |  overflow: hidden; pointer-events: none; }
      |/* text as written (Part.code): lines kept, monospace, the current ones marked */
      |body .okay-mark-code { display: block; }
      |/* lines one under the other, no group gap between them (a group's 12px gap made code double-spaced) */
      |body .okay-mark-code > .okay-group { font-family: var(--okay-mono); font-size: 0.85em; line-height: 1.45;
      |  background: var(--okay-surface); border: 1px solid var(--okay-border); border-radius: 10px;
      |  padding: 10px 0; overflow-x: auto; gap: 0; }
      |body .okay-mark-code .okay-mark-code-line, body .okay-mark-code .okay-mark-code-line-current { display: block; }
      |body .okay-mark-code .okay-text { margin: 0; padding: 0 14px; white-space: pre; font-family: inherit; }
      |body .okay-mark-code-line-current > .okay-text { background: color-mix(in srgb, var(--okay-accent) 16%,
      |  transparent); box-shadow: inset 3px 0 0 var(--okay-accent); }
      |/* a chart (Part.series): the lines drawn by the face, one colour a series by order, a faint grid */
      |body .okay-mark-series .okay-picture { height: auto; }
      |body .okay-mark-series-0, body .okay-mark-series-key-0 { color: var(--okay-accent); }
      |body .okay-mark-series-1, body .okay-mark-series-key-1 { color: #e86bd0; }
      |body .okay-mark-series-2, body .okay-mark-series-key-2 { color: #f2b84b; }
      |body .okay-mark-series-3, body .okay-mark-series-key-3 { color: #5ad17a; }
      |body .okay-mark-series-4, body .okay-mark-series-key-4 { color: #b98cff; }
      |body .okay-mark-series-5, body .okay-mark-series-key-5 { color: #ff8a5b; }
      |body .okay-mark-series-grid { color: var(--okay-border); }
      |body .okay-mark-series .okay-picture-label { font-size: 9px; fill: var(--okay-muted); }
      |body .okay-form input[type="checkbox"] { width: 22px; height: 22px; padding: 0; align-self: flex-start;
      |  margin: 8px 0;
      |  accent-color: var(--okay-accent); }
      |""".stripMargin

  /** okay-ui's look: forms and tables as cards, the fields side by side on a wide screen, the actions that go back
   * outlined; `accent` for buttons and links, `deep` for the page's bar, light or dark by `scheme` */
  def calm(accent: String = "#3b5bdb", deep: String = "#1e2a5a", scheme: Scheme = Scheme.Auto): Skin =
    val a = Color(accent).hex
    val d = Color(deep).hex
    val light = "--okay-fg: #1b2030; --okay-bg: #f4f5f9; --okay-muted: #5e6578; --okay-surface: #ffffff; " +
      "--okay-border: #dcdfe8; --okay-warning: #9a6700; --okay-problem: #c92a2a; " +
      "--ui-shadow: 0 1px 2px rgba(20, 24, 40, 0.06), 0 8px 24px rgba(20, 24, 40, 0.06);"
    val dark = "--okay-fg: #e6e8ef; --okay-bg: #12141b; --okay-muted: #9aa1b2; --okay-surface: #1b1e28; " +
      "--okay-border: #2e3342; --okay-warning: #e3b341; --okay-problem: #ff6b6b; " +
      "--ui-shadow: 0 1px 2px rgba(0, 0, 0, 0.3), 0 8px 24px rgba(0, 0, 0, 0.25);"
    val tokens = s"""|:root:root {
      |  --ui-accent: $a; --ui-deep: $d; --okay-accent: var(--ui-accent);
      |  --ui-soft: color-mix(in srgb, var(--ui-accent) 10%, var(--okay-surface));
      |  --okay-font: "Inter", system-ui, -apple-system, "Segoe UI", sans-serif;
      |  --okay-mono: ui-monospace, "SF Mono", Menlo, monospace;
      |  --okay-size: 16px; --okay-space: 8px; --okay-measure: 1120px;
      |  ${if scheme == Scheme.Dark then dark else light}
      |}
      |""".stripMargin
    val auto = if scheme == Scheme.Auto then s"@media (prefers-color-scheme: dark) { :root:root { $dark } }\n" else ""
    val theme = Theme.light.copy(palette = Theme.light.palette.copy(accent = Color(a)))
    Skin(Look.default.copy(theme = theme), tokens + auto + rules)

  /** okay-faces' own look alone: no stylesheet of okay-ui's */
  val plain: Skin = Skin(Look.default, "")

  /** what a page wears when nothing is said */
  val default: Skin = calm()
