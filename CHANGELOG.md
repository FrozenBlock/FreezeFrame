Please clear changelog after each release.
Put the changelog BELOW the dashes. ANYTHING ABOVE IS IGNORED.
-----------------
- Added the `Minecraft Snap` advancement for taking a photo of a mob.
- Added the `A Permanent Memory` advancement for taking a photo and printing it out.
- Added the `Ender-Vision` advancement for taking a photo of an Enderman using the `Inverted` Film Filter.
- Added the `freezeframe:take_photograph` Advancement Criteria Trigger Type with the following format:
  - `player` (Optional): An Entity Predicate to test against the Player.
  - `item` (Optional): An Item Predicate to test against the Item used to take the photograph.
- Added the `freezeframe:print_photograph` Advancement Criteria Trigger Type with the following format:
  - `player` (Optional): An Entity Predicate to test against the Player.
  - `player_must_be_photographer`: Whether the Player printing the photograph must also be its photographer.
  - `allow_copy`: Whether the photograph being printed can be a copy of another photograph.
- Added the `freezeframe:film_filter` Data Component Predicate Type with the following format:
  - `layers` (Optional): A list of Film Filter Layer Predicates to test against a Film Filter Component.
    - The format for each Film Filter Layer Predicate is simply the format of a Film Filter Layer itself.
- Improved the Photograph Tracker to now support more edge-cases, resolving issues that would incorrectly delete Photographs when enabled:
  - Placing and removing Photographs from Item Frames in Creative Mode.
  - Giving an Armor Stand a Photograph in Creative Mode.
  - Giving an Allay a Photograph in Creative Mode.
  - Using pick-block to obtain a new Photograph Item Stack in Creative Mode.
- Very slightly improved the performance cost of rendering photographs.

### 26.4+
- Fixed Rain and Snow falling through Developing Tables.
- Fixed the game crashing when using an Item whose `freezeframe:scope_zoom_config` component doesn't allow for any zooming.
- Fixed Photographs being deleted when renaming them on Film.
- Fixed Photographs being deleted when an Explosion or a Piston breaks the Item Frame holding them.
- Fixed players being kicked from servers when using Pick Block on an Item inside of a container in Creative Mode.
- Fixed the delete button, the scroller, and the Photographs of the Film screen not responding to clicks.
- Fixed the scroller of Developing Tables not following the mouse.
- Fixed the config option hiding the crosshair while scoping having no effect on NeoForge.
- Fixed video memory not being freed after taking a Photograph.
- Fixed worlds being left without an icon when taking a Photograph before the game saved one.
- Fixed Photographs being deleted after removing them from Film while the `Photograph Tracking` config option is disabled.
- Fixed players being unable to join servers without Freeze Frame on NeoForge.
