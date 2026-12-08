# Changelog

## 0.1.1
- Fix: a leashed wandering trader that despawned when its time ran out took the lead with it. The lead now drops first.
- Fix: a `config/lumenleash.json` with a syntax error was overwritten with the defaults. It is now left untouched (defaults apply until fixed).

## 0.1.0
- First release: villagers and wandering traders can be leashed like any other mob (lead in hand, fence posts, drops as an item when it breaks). Each one has a switch in `config/lumenleash.json`. Server-side only, vanilla clients draw the lead.
