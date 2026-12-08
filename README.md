LumenLeash
==========

![LumenLeash](docs/thumbnail.png)

**Report issues to:** https://github.com/lumenmcsmp/LumenLeash/issues

Lets villagers and wandering traders be leashed, like any other mob. **Server-side only**: vanilla clients already draw the lead, so players do not need the mod. Depends only on Fabric API. It registers no items, blocks, entities, commands or screens.

## How it works
- Right-click a villager or wandering trader with a lead in your hand: it is tied to you. The trading window does not open.
- Right-click a fence with the lead: it is tied to the post. Click the knot to take the lead back, then click the mob again to let it go (the lead drops as an item, once).
- If you walk too far the lead snaps and drops as an item. Pulling and dragging work as in vanilla.
- Without a lead in your hand, trading works as always.
- A wandering trader still despawns when its time is up, leashed or not; the lead drops as an item.

## Config
`config/lumenleash.json`, created on first start:
```json
{
  "villagers": true,
  "wanderingTrader": true
}
```
Set one to `false` and that mob behaves exactly like vanilla. Restart the server to apply changes. Mobs that were already leashed stay leashed; free them with shears, by punching the fence knot or by breaking the fence. A file with a syntax error is left as it is and the defaults apply.

## Building
`gradle build`, and `gradle runServerTest` for the headless server test. Minecraft 26.3, Java 25, Fabric. MIT license.
