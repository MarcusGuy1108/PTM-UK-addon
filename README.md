# PTM UK Addon

UK road furniture for [Public Transport Mod 2](https://www.curseforge.com/minecraft/mc-mods/public-transport-mod) (PTM2) on **Minecraft Forge 1.20.1**.

## What's in it so far

### UK signal heads

All of them are real PTM2 traffic lights: PTM2's intersection controller switches them and its AI cars (and pedestrians, for the crossing heads) obey them.

| Head | LED | LED, tunnel hoods | Classic bulb |
|---|:-:|:-:|:-:|
| Signal (red / amber / green) | ✓ | ✓ | ✓ (also with large green "pod") |
| Left / right / ahead green-arrow signal | ✓ | ✓ | ✓ |
| Left / right filter signal (extra green filter arrow) | ✓ | ✓ | ✓ |
| Cycle signal (bicycle symbols) | ✓ | | |
| Low-level cycle signal (eye height) | ✓ | | |
| Far-side pedestrian signal (pelican, flashing green man) | ✓ | | ✓ |
| Puffin near-side pedestrian signal | ✓ | | |
| Toucan signal (green man + green cycle) | ✓ | | |

- **LED**: modern LED heads with short angled cowls.
- **LED, tunnel hoods**: LED heads with long tunnel hoods.
- **Classic bulb**: older incandescent heads with deep hoods, fresnel lenses and a visible bulb. Their lamps **fade** on and off like real filament bulbs; LED heads switch instantly.
- **Classic bulb, large green**: older layout with small red and amber aspects over a big 300 mm green "pod", on a light grey board.

LED pedestrian heads have round dot-matrix lenses with cowls, as on current UK crossings.

Vehicle heads come with a grey backing board with a white border. **Sneak + right-click with an empty hand** removes or adds the board.

They show the proper UK sequence: **red → red + amber → green → amber → red**. They never flash green, and they flash amber if PTM2's intersection is in night mode. On crossings:

- Pelican heads flash the green man.
- Puffin heads show the red man during clearance.
- Toucan heads go blank during clearance.

### Poles

UK poles that PTM2 treats as its own streetposts, so UK heads and PTM2's own lights and signs mount on them:

- **Traffic signal pole**, black or galvanised (114 mm), with ground collar and domed cap.
- **Sign pole**, galvanised or black (76 mm), with plastic cap.

Heads mounted on a pole sit a small gap off it on clamp brackets, as on real UK poles. Put a head or sign straight on top of a UK pole and the pole carries on up behind it, the UK way. Mount two heads back to back on one pole for primary and secondary signals.

### Signal furniture

These are decorative and line up with the head above or below:

- **Illuminated sign plates** that go under a head: No Left Turn, No Right Turn, No U-Turn, Ahead Only, Turn Left, Turn Right, and Except Buses, Taxis & Cycles. Sneak + right-click toggles their board.
- **Vehicle detector** that sits on top of a head.
- **Pedestrian push-button unit**: "PEDESTRIANS push button and wait for signal opposite", wait / cross with care diagram and yellow tactile cones. Press it (right-click) and WAIT lights up for 10 seconds.

### Street furniture

In the **UK Street Furniture** tab:

- **Bins:** wheelie bins (black, grey, green, blue, brown), communal 1100 L bin, litter bin, dog waste bin, grit bin.
- **Street icons:** pillar box, red K6 telephone box, bus shelter, bus stop with timetable case.
- **Seating and cycles:** benches (steel, wood), cycle stand.
- **Bollards and crossings:** cast iron and steel bollards, illuminated keep-left bollard, Belisha beacon.
- **Parking and charging:** pay and display machine, parking meter, EV charging point.
- **Roadside utilities:** telecoms cabinet, signal controller cabinet, feeder pillar, fire hydrant marker, manhole cover, drain grate.
- **Street lights:** LED and old sodium lanterns. Put them on top of a UK pole and the arm reaches out over the road.
- **Speed cameras:**
  - Gatso: rear facing; put it on top of a UK sign pole.
  - Truvelo: forward facing, on its own post.
  - SPECS average-speed camera: on an arm; put it on top of a pole.
  - The matching speed camera sign is in the road signs tab.
- **Road works:** traffic cone, red and white barrier, ROAD CLOSED sign.
- **Motorway roadside:** concrete step barrier, Armco crash barrier (connects like a fence), orange SOS emergency phone, marker post.
- **Fences:** palisade, black railings, pedestrian guardrail (galvanised or black), close board, Heras temporary fencing. They connect like vanilla fences.
- **Town centre:** a black **heritage lamp post** (in the poles tab: stack it like the other poles; the bottom one gets a cast iron base) with a **globe lantern** or a **cluster of five globes** on top, lit at night; **brick planters** with shrubs and flowers (line them up for a long bed); black **flower troughs**; **shop awnings** in green or red stripes (put one on the wall just over a shop window and it slopes out over the pavement); and a **tower clock**, a dial three blocks across in a stone surround, for the side of a clock tower.

### Section Mover (copy and move big parts of the world)

The **Section Mover** (in the **UK Buildings** tab, creative mode or op only) copies a big area of the world to a file and pastes it anywhere: somewhere else in this world, or in another world altogether, so you can take parts of a town from an old save into a new one and move them around.

- **Pick an area:** right-click one corner, then the opposite corner. It aims as far as the Prefab Tool (128 blocks); aim at the sky and it takes the block under your feet, so you can fly to each corner of a big area. The outline shows the area. The copy runs from 8 blocks below the lower corner (foundations, cellars and the ground) to the top of whatever's there, up to 4,096 blocks each way.
- **Copy:** sneak + right-click, type a name and press **Copy the area**. It copies a little each tick, with progress over the hotbar, so a whole town doesn't freeze the game. Sections are saved under `ptmuk/sections` in the game folder (or the server's folder), so every world on this game can use them.
- **Paste:** sneak + right-click and click a section. The outline shows where it'll go: the first corner you clicked goes on the block you aim at, so aim at the ground where it should start. **R** (or **Turn**) turns it a quarter, **Mirror** flips it, and **Air: clears** clears what's in the way (**keeps what's there** pastes only the blocks). Right-click to paste. Chests, signs, shop signs and other block entities come with their contents, stairs and doors turn with it, and PTM2's pavements register for pedestrians.
- **Undo the last paste** puts back what was there before (it's saved before every paste). **Pick a new area** goes back to picking corners; **Delete** removes a saved section.
- **From the Road Planner's map** (easier for huge areas): press **Move** at the top. Drag a box over the area on the map (the red dot marks the corner it's pasted from), type a name and press **Copy the box**: it copies from the ground at that corner, 8 blocks down, up to the top of whatever's there. To paste, click a saved section in the list: its outline follows the mouse; click the map where its first corner goes (**R** or **Turn** turns it, **Mirror** flips it) and press **Paste it here**. **Height: ground** puts it on the ground there; **as copied** puts it back at the height it came from (moving things about in the same world). **Undo the last paste** and **Delete** are there too. The same sections are shared with the Section Mover.
- Not copied: mobs and other entities (item frames, armour stands, PTM2's vehicles), road names on the map, and what PTM2 keeps in its own data rather than in blocks: its AI traffic routes and how they join up, and its junction and traffic light setups. Pasted roads look the same, but PTM2's cars won't drive them or the lights switch until those are set up again (with PTM2's own tools, or by building the roads with the Road Planner).

### Shop names

Every shop, pub, takeaway, bank and church the Road Planner, the Town Builder or the Prefab Tool puts up gets a name of its own, made up the British way for its kind of shop, with a line under it and a sign colour to suit: chippies (THE CODFATHER, SMITH'S FISH BAR, THE MARKET CHIPPY, BATTER DAYS), Chinese takeaways (JADE GARDEN, WOK THIS WAY), kebab and pizza shops, pharmacies (PATEL PHARMACY, HEALTHWISE), cafes (THE DAILY GRIND, BEV'S CAFE), newsagents (KHAN NEWS, OPEN ALL HOURS), bakers, bookies, barbers (CURL UP & DYE, SHARP CUTS), games and phone shops, estate agents (HUGHES & MASON), launderettes, wine and cocktail bars, pound shops, pubs (THE GOLDEN STAG, THE ROSE & CROWN, THE PRIORY ARMS), banks and building societies, Indian, Italian and peri-peri restaurants, nightclubs, guest houses and churches (ST ANDREW'S, HOLY TRINITY). Retail park units and drive-thrus vary the same way. The name comes from where the building stands, so a high street has a different mix of names from the next town's, and the planner and the builder agree. Rename any sign in game as before.

### Prefab buildings

The **Prefab Tool** (in the **UK Buildings** tab, creative mode only) places ready-made British buildings to fill gaps in a town:

- **Sneak + right-click** to open the catalogue: pick a building from Houses, Estates, Flats, Shops, Food & Drink, Pubs & Bars, Hotels, Commercial, Offices, Civic or Other (or your own schematics in Custom), with a picture and its size.
- **Right-click** to place it where you're looking. Its front faces you, and the middle of its front edge goes on the block you're aiming at. An outline shows where it will go, with the front edge in green.
- **R** (or **Turn 90°** in the catalogue) turns it. **Mirrored** flips it left to right.
- **Undo last placed** puts back what was there before (the last 8 placements).
- **Custom** tab: import your own schematics. Put `.schem` (WorldEdit / Sponge), `.schematic` (old MCEdit / WorldEdit, or Sponge saved with that name), `.litematic` (Litematica, every region) or `.nbt` (structure block) files in the `schematics` folder in your game folder (**Open folder** opens it; WorldEdit's `config/worldedit/schematics` is listed too), press **Refresh** and pick one. It's read on your computer, shown as a map from above, and sent to the server; then place it like any prefab, turned, mirrored and undone the same way. Its south side counts as the front (the bottom of the map). **Bottom layer** chooses whether its lowest layer replaces the ground or sits on top of it. Blocks and chests from older game versions are brought up to date; blocks from mods you don't have are left out (it says how many). Up to 8 million blocks in its box.
- **3D models** go in the same folder: `.obj` (with its `.mtl` and textures beside it), `.gltf` (with its `.bin` and textures) or `.glb`, as Blender exports them (Y up, in metres; no Draco compression). Each is turned into blocks at the Road Planner's scale (1.8 blocks a metre, or your imported map's scale): every block its surface passes through, as the block nearest its colour there (from 84 building blocks, the UK bricks, render, stone and roof tiles among them). Hollow: walls and roofs, no insides. Name the file `name@lat,lon.obj` (or export a glTF with Blender's custom properties on, so Blosm's scene lat and lon go with it) and **Place at its real spot** puts it where it really is on the map imported into a Road Planner you're carrying (go within 150 blocks of the spot first): north stays north, the rest of the Custom tab works as for schematics.
- The ground layer replaces the surface it stands on, and on a slope the gap underneath is filled in so it doesn't float. The whole area has to be loaded, so stand near the middle of where a big estate will go.

The buildings use vanilla blocks wherever they can, plus the mod's roofing, brick, windows and shop signs. They have furnished interiors, lights that show through the windows at night, gardens and bins.

Every home has a kitchen, a bed, and a bathroom with a toilet, a basin and a bath or shower. Upstairs in a house, a landing leads off the stairs with a door to each bedroom and to the bathroom. Hotel rooms each have a walled en-suite. Blocks of flats have a hall or corridor round the stairs, and each flat has its own front door off it. Inside a flat:

- a bathroom with its own door;
- a bedroom with a door and a window (a big flat has two or three; a small one is a studio, with the bed in the living room);
- a kitchen and a sofa with a TV in the rest.

Flats over shops and pubs are laid out the same way. Shops are fitted with the mod's shop fittings: shelves and chillers, cake displays, tills and coffee machines on the counters, fryers, barber's chairs and clothes rails.

They are built to the same scale as the Road Planner's roads and real maps (about 1.8 blocks to a metre: a 6-block lane is a real 3.3 m lane), so a street of them lines up with an imported map: storeys are 5 blocks floor to floor (4-block ceilings) in houses, offices and flats, a little more for shop floors and entrance lobbies, plots are about real widths (a Victorian terraced house is 8 blocks wide, a new-build detached house 21) and a 16-storey tower block is 85 blocks tall. The big sheds, campuses and country houses (supermarkets, the cinema, retail parks, the bus garage, the big schools, the leisure centre, the petrol station, the drive-thru and the two country houses) were already about real size and stay as they were.

- **Houses:** Victorian terraced house (stock brick or red brick) and a terrace of four, Edwardian and 1930s semi-detached pairs, a terrace of four post-war council houses, a new-build detached house with a bedroom over its garage, a 1960s bungalow, a Georgian townhouse. Bigger houses: a double-fronted Victorian villa, an Edwardian Arts & Crafts house, an executive detached house with double garage, a 1930s mock-Tudor detached house, a Georgian country house with portico, wings and formal gardens, and a thatched cottage. The biggest is a red-brick **country mansion** (60 x 64): four bedrooms (two en-suite), a family bathroom, drawing, dining and family rooms, a study, a big kitchen and a boot room, round a block-paved courtyard with a fountain, room to park and a car care corner with a lift and workbench; a separate four-bay coach house garage with a workshop, joined to the house by a covered walkway; and behind it a terrace, a swimming pool sunk into the ground with a pool house, lawns, a greenhouse and vegetable beds.
- **Estates:** whole streets with roads, pavements, kerbs and street lights, opening onto your road at the front: a 1930s semi-detached cul-de-sac (ten homes), a Victorian terraced street (fourteen homes), a post-war council estate round a green with a playground, flats and lock-up garages, a new-build cul-de-sac (eight detached homes), and a tower block estate with maisonettes, car park and playground.
- **Shopfronts:** Victorian (stone pilasters, green tiled riser, timber door, cornice over a gold-on-green fascia) and modern (grey frame, tall glazing, lit fascia), 5, 7, 9 or 11 wide, to refit an old build's shops without knocking them down. Stand on the pavement and aim at the block in front of the wall where the middle of the shop goes: the shopfront replaces that stretch of wall up to the fascia, and the pavement in front (and anything on it) and the wall above are left as they are. Right-click the sign to name the shop.
- **Shops:** a corner shop with a flat above, a Victorian high street parade of three shops, a Portland stone bank, a modern convenience store, and terraced high street units that line up in a row (each with its fit-out, stairs to a flat or offices above, a roof and a back yard): a video game shop, a pharmacy, a newsagent with a parcels counter, a bookmakers, a launderette, a barber's, a phone shop, an estate agent and a discount variety store. Bigger: a four-storey Edwardian department store, a three-floor high street fashion store and an out-of-town fashion store with a lit glass entrance block.
- **Food & Drink:** a fish and chip shop, a Chinese takeaway, a kebab and pizza shop, a pizza delivery takeaway, a bakery, a coffee shop, a peri-peri chicken restaurant, an Italian pizza restaurant, an Indian restaurant, a cafe and takeaway pair and a drive-thru.
- **Pubs & Bars:** the Victorian corner pub, a big town-centre pub with an island bar, a function room and a beer garden, a Georgian coaching inn with rooms and a carriage arch, a thatched country pub, a 1960s estate pub with a pool table and darts, a gastropub, a cocktail bar with a light-up dance floor, a wine bar and a nightclub.
- **Hotels:** a budget hotel with 30 rooms, a grand Victorian hotel and a seaside B&B.
- **Street fronts:** the shops, takeaways, restaurants, pubs and hotels all have what a real one has on its front: stone sills under the upper windows, a downpipe down one end, a burglar alarm box, often a satellite dish where people live upstairs, roller shutter boxes over takeaway and small-shop windows, coach lanterns by a pub's or hotel's door and hanging baskets along a pub's front, an A-board on the pavement outside cafes, restaurants and pubs, and air conditioning units on flat roofs (big sheds too). The modern-style units have wide grey-framed windows in render or brick, and the Corn Exchange pub has stone pilasters and a cornice.
- **Civic:** a Victorian parish church, a library, a police station with cells, a fire station with appliance bays and a drill tower, a GP surgery, a Victorian primary school, a large modern primary school, a secondary academy (three storeys of classrooms, labs and computer rooms, a sports hall, canteen, library, all-weather pitch and bus bays), a leisure centre with a swimming pool, a village hall and a Victorian **clock tower** (red brick and Portland stone, an arched door, a statue in a niche, a clock on every side and a slate spire).
- **Commercial:** a **retail park terrace** (100 x 74) of five big units under a canopy on tall masts, with a landscaped car park, zebra crossings, bollards and trolley bays; a smaller three-unit retail park; a DIY warehouse with a garden centre; a gym; a bus garage; a **multiplex cinema** (56 x 64) with a car park, a glass foyer with box office, ticket machines, popcorn, drinks and pick and mix, and a corridor to four stadium-seated screens with a projector over each; a **supermarket superstore** and a **discount supermarket** (48 x 58) with car parks, trolleys, cash machines, checkouts and self-checkouts, aisles of shelves, chillers, freezers and fruit and veg; a **main dealer car dealership** (72 x 64): a forecourt of new cars behind bollards and flags, a totem sign, a double-height glass showroom with a tall entrance portal, cars on display, a reception desk, sales desks and a customer lounge, service reception and a workshop with roller doors, car lifts (one car up on a lift) and a parts store, a valeting bay with a car wash, customer parking and a yard of cars waiting for service; The cinema, supermarket, dealership and restaurant names (CUBEPLEX, FRESHWAYS, SAVEMORE, ROADSTAR MOTORS, BUN & GONE) are all made up.
- **Offices:** a modern glass office block, a 1960s concrete office block, a 1990s brick office.
- **Flats:** 16- and 24-storey council tower blocks, a 12-storey 1960s slab block, a 24-storey modern residential tower, a 7-storey courtyard apartment block, a 1930s mansion block, a modern apartment block, 1960s deck-access flats and a maisonette block.
- **Other:** a Victorian parish church, a petrol station with a canopy over two pump islands, EV chargers, a kiosk shop, a price sign, an air and water machine and a working car wash.

All the shop, restaurant, pub, hotel, school and office names are made up. Change them in game: right-click a shop sign. Shop signs stacked on top of each other join into one taller sign with bigger writing (up to 8 high and 24 wide); the bottom left-hand board holds the text.

**Your own logos on signs:** put PNG pictures (with see-through backgrounds for lettering) in the `ptmuk/images` folder in your game folder (the sign editor's **Open folder** button opens it), right-click a shop sign and click **Picture** through to yours. With no shop name the picture fills the whole sign (so make the sign the shape of the logo: 8 wide and 2 high for a long one); with a name it sits at the left of it. **Board: None (on the wall)** takes the painted board away, so the logo or lettering goes straight on the brick, like the big letters on a supermarket or shopping centre. The mod comes with no real logos: the pictures are your own files, and each player's game shows the ones in its own folder (on a server, everyone who should see a logo needs the file too).

Every building is checked when the prefabs are generated: no gaps beside windows or doors, every staircase climbable (Minecraft needs three blocks of headroom over each step, not two, or you bump your head stepping up), every door with somewhere to stand on both sides (no wall, counter or sofa in the way), and every room reachable on foot from the street. That means in through the doors and up the stairs and steps, not by jumping onto furniture or counters, so a landing with no way up, a room with no door or a corner shut off by a bed shows up. Lofts under the roof with no window are left out. Rooms left with nothing in them are listed too, and have been furnished: tills and desks in the bank, kitchens, tables, sofas and beds in the deck-access flats, workbenches and tool chests in the garages, lecterns and plants on the school and village hall stages, benches and a lifeguard chair at the pool. Garages open with their up-and-over doors (click any panel) or a door from the house.

### Construction Tool

Find **Construction Tool** under UK Buildings or use `/give @s ptmuk:construction_tool`. Use creative mode or operator permissions. The Road Planner still opens the map.

1. Shift + right-click to select Roads or Buildings. Click the type to cycle through the presets. Roads have lighting and lane settings. Building sites have lighting, trees and optional parking where space permits. Choose Apply.
2. Face into the site from the street and right-click the ground at the first point. Walk to the other end of the road or opposite corner and right-click again. Keep marks within 128 blocks of the first point, or 280 for a town. Roads need at least 12 blocks of horizontal length.
3. Review the outline. It shows approximate widths and building envelopes at the second mark's elevation. Terrain levelling, road ends and foundations may extend beyond it.
4. Shift + right-click again. Check the summary and choose **Build on marked ground** to confirm, or **Clear marks** to start over. Changing settings clears the old marks when applied. Reuse the same tool for the next site.

Try 25 × 19 for one modern apartment building or 50 × 55 for two with parking. For rectangular sites with **Front road**, the residential street occupies extra space outside the marked frontage. Leave the gold strip clear. Clear any current marks to reveal **Undo build**. This uses your shared Road Planner and Construction Tool history. Wait for restoration to finish before editing that site.

#### Custom plots and estates

- **Custom flats** fit complete 16 × 16 bays inside the boundary. Choose 2–6 floors and up to 16 bays. Each floor has a landing and a furnished flat with a separate bedroom and bathroom.
- **Custom house** scales from 16 × 16 to 24 × 20 as the garden permits. Allow at least 18 × 20, or 26 × 24 for the largest size.
- **Town** lays out estate streets and plots together. Mark at least 120 × 80, up to 200 blocks per side. Choose mixed, winding, terraces, detached or flats. Shops also toggles civic buildings. Outlines use winding streets. Gold lines approximate road segments, including straight lines between the ends of bends. The preview does not show individual town buildings.
- **Drive-thru** offers burgers, coffee, chicken or bakery. **Retail park** and **Parade** offer a shop mix selector. Small frontages can limit the variety.

For **Custom flats** or **Town**, switch Rectangle to **Outline** and apply. Right-click 3–24 corners in order. Leave the final edge open. Shift + right-click and choose **Preview outline**, then review before confirming. **Remove point** undoes the last corner. For an L-shaped block, try offsets (0,0), (48,0), (48,16), (16,16), (16,48), (0,48) from your first point.


### Road Planner (roads and junctions)

The **Road Planner** (UK Buildings tab, creative mode) opens a top-down map of the area round you to draw roads on, then builds them for you, junctions and all.

- **Draw:** click to lay a road point by point; it curves smoothly through the points. End on another road to join it (that makes a junction), or right-click to finish. Right-drag or WASD moves the map, the scroll wheel zooms.
- **Edit:** drag points around, drag the dot in the middle of a road to bend it, Delete removes, Ctrl+Z undoes. Select a point to change its junction, or a road to change its lanes, markings and pavements.
- The map reaches 24 chunks each way whatever your render distance (handy with Distant Horizons): the server sends what your game hasn't loaded, read from the saved world without loading or generating anything, and roads level against the real ground there too.
- The map shows exactly what will be built before you press **Build**. Building happens over a few seconds so big plans don't freeze the game. **Undo** puts everything back, and the plan stays on the item so you can change it and build again.
- **Follow an old road** (in Draw mode): click a road that's already built in the world and the planner follows it both ways down its middle to its junctions and ends, measuring its width and pavements, and turns it into planner roads of that width. It works out what the road is made of from round where you click, so patchy roads of several blocks, full-block painted lines, drains, crossings, carpet markings and slab steps on hills are all followed (click anywhere on the surface, a line or a speck included). Follow the other roads and they join up at the junctions; then pick a style and **Build** to rebuild them properly, on the same line. **Follow: just 40 blocks each way** (the button under it) follows only a piece of road round the click: use it where a new road will join an old one, then draw the new road from the middle of the piece for a proper junction. Its ends are open: the builder stops square there and leaves the old road beyond as it is (no kerb, pavement or new ground across it). Any road end can be set the same way in Edit mode (**Road end: old road carries on**).

Roads come in UK styles you can mix and adjust: main road (21 wide: two 6-block lanes, dashed centre line and 4-block pavements), residential street (15 wide), high street, wide 4-lane road, dual carriageway with a central reservation and crash barrier, country road with grass verges, one-way street and slip road. Each has settings for lanes, lane width, centre line (dashed, hazard, double white or none), pavement width and surface (light grey concrete, tarmac, paving slabs or block paving), grass verge, zebra crossings, raised kerbs, street lights, white edge lines and yellow lines (single, double, auto: single along the road and double near junctions, or bays: double near junctions and parking bays between), and cycle lanes.

Junctions:

- **Give way** (the default where three or more roads meet): rounded kerbs, the main road's lines carry through, two broken give-way lines and a triangle on the side roads. **Stop** junctions get a solid stop line with STOP written before it.
- **Roundabouts:** a kerbed central island sized to the roads (or a size you pick) with a black and white chevron board facing each entry, a single broken give-way line at every entry, hatched splitter islands between the ways in and out with a raised kerbed nose and a keep left sign by the ring, and a roundabout warning triangle and SLOW on the road coming up to it. **Mini roundabouts** get a round white painted disc and the blue mini roundabout sign at each entry.
  - **Shape:** select a roundabout's point and press **Shape** for round, oval, long oval or very long: the roundabout stretched along the roads that run most nearly straight through it (the ring follows round its ends and along its straight sides, and PTM2's traffic does too).
  - **Lanes round:** **2** gives a bigger roundabout with two lanes round it, a broken lane line down the middle of the ring, and PTM2's traffic in both: the kerb lane of each way in joins the outside lane, the others the inside lane, which moves out to the outside lane to leave.
- **Flared approaches:** select a junction's point and press **Flare roads**. Every one-lane road into it widens to two lanes each way for its last 60 blocks (narrowing back with a taper), so at traffic lights there's a lane for left and on and one for right and on, with arrows (sometimes left only), and at a roundabout two lanes come up to the give way line.
- **Left turn filters:** select a junction's point and press **Left filters**. Each road gets a one-way slip road off its kerb side about 60 blocks before the junction, onto the road on its left, bowed out round a pavement island at each corner, so traffic turning left keeps out of the junction.
- **Two lanes into one:** where a road runs on into a narrower one (a four-lane road into a two-lane one, say, or a flared approach back to one lane) the wider road narrows over a taper instead of stepping in: the lane line between the lanes ends with it, three bent arrows in the lane that ends tell its traffic to move over, and PTM2's traffic in both lanes carries on into the one. Going the other way the lane opens up again.
- **Turning circles:** select the point at the end of a road and press **Road end** until it says **turning circle**: the end widens to a circle to turn round in, kerbs and pavement round it. The closes in a town get one.
- **Bus stops:** select a road, press **Add a bus stop** and click beside the road on the side it goes. Each stop gets a yellow bus stop box along the kerb with BUS STOP written in it (nothing else painted inside it), the red and white bus stop flag on the kerb side of the pavement at the front of the box, and a shelter at the back of the pavement facing the road (where the pavement's wide enough; **Shelter: no** leaves it out). In the kerb lane at the stop, PTM2's **transport point** (the transport AI block) goes in place of an ordinary traffic point, still joined into the lane, and a **PTM2 station and platform** named after the stop are set up round it, so the stop can go on PTM2's bus routes and its buses stop there; the flag and any countdown board show its name. A new stop is named after its road; click its marker on the map to rename it, move it to the **Other side** or **Delete** it. A town's main road gets a pair of stops (one each side) about every 240 blocks, named after the side street nearest each.
- **Traffic lights:** stop lines, a pedestrian crossing on every arm with red tactile paving at the dropped kerbs and LOOK RIGHT (LOOK LEFT where the traffic comes the other way) by each kerb, and black UK signal poles with LED heads laid out as at a UK junction: each approach has its primary signal on the near side at the stop line (and another on the off side where two lanes come up to it) and a secondary across the junction on the far right, on the same pole as the primary for the traffic coming the other way (or on the far pavement at the top of a T), with a push-button unit for the crossing. A PTM2 intersection is set up automatically so the lights cycle straight away and PTM2's AI traffic obeys them.
- **Slip roads:** draw a one-way road onto a dual carriageway (or hold Shift when ending on any road) and it merges into the side of the road with a taper instead of making a junction.
- **Bridges:** select a road and set **Goes under: yes**. It's built first, at ground level, and any road crossing it (without a junction) is raised over it with at least 5 blocks of headroom: it climbs to it on an embankment at no more than 1 in 10, crosses on a concrete deck with a guard rail along each side, and the embankment beside the road underneath is faced in concrete (the abutments). Nothing else is put over the gap (a roundabout's middle stays open), and street lights and signs that would hit a deck are left out. PTM2's traffic carries on from the road over to the road under where one runs into the other.
- **Motorway junctions:** where a road meets a dual carriageway, select the point where they meet, pick **Motorway jn** and press **Make it**. The motorway goes under the junction and four slip roads (off before it and on after it, each way) leave and join it with tapers, climbing to the junction on embankments. The layouts:
  - **Roundabout over it:** the classic big roundabout over the motorway on two bridges, the slip roads and the road joining it in between.
  - **Oval roundabout:** a roundabout stretched along the road across the motorway (like the M20's junction 10a): its straight sides are the two bridges, and the road and the slip roads join its ends either side. It lies along the road, so it suits a road crossing at a slant.
  - **Dumbbell:** a roundabout each side of the motorway joined by one bridge; the slip roads join the one on their side.
  - **Diamond (lights):** traffic lights each side where the slip roads meet the road, joined by one bridge.
  - **Auto** picks one to suit: a big road crossing square on gets the big roundabout or the oval, a big road at a slant the oval, a minor road a dumbbell, and where other roads or ground kept clear are close by, the compact diamond; between those it varies from junction to junction. The motorway needs to run on about 200 blocks each way for the slip roads. Change anything afterwards like any other roads (Undo takes it back).

Streets come out looking like London's:

- **Junction signs:** a give way or stop sign on a galvanised pole on the left at every give way or stop line (roundabout entries included), and no entry signs both sides where a one-way street comes out.
- **Direction signs:** a white map-type sign on its legs at the back of the pavement about 30 blocks before every roundabout, and before junctions on roads with a centre line (along the main road, and every way into traffic lights or a mini roundabout). It draws the junction as it is (crossroads, T-junction, roundabout) and says where each road goes: the nearest PTM2 district that way (or **Town Centre** for a town you laid out with the planner) and the nearest PTM2 station, or else the road's name. Right-click one to change it like any direction sign.
- **Street nameplates:** a black-on-white nameplate on posts at the back of the pavement on each corner of a junction, a few blocks along the street going off there, with its name and facing it. Streets you draw get a British street name when they're built (carried on through bends, and shown on the map); streets without pavements (motorways, country lanes) don't.
- **Zebra crossings:** the high street style (or any road with **Zebra: yes**) gets one halfway along each stretch between junctions: black and white stripes, give way lines, white zig-zags along the kerbs and down the middle, dropped kerbs with tactile paving and a Belisha beacon each end. PTM2's cars stop for people crossing.
- **Yellow box junctions:** where the roads cross at every traffic light junction is hatched in yellow inside a yellow border.
- **Lane arrows:** at traffic lights (and wherever two or more lanes come up to a junction or roundabout) each lane gets PTM2 arrows for where it goes: left and on by the kerb, right and on in the outside lane, left/right out of a side road. Now and then at traffic lights the kerb lane of two or more is **left turn only**, and PTM2's cars keep to it.
- **Side streets:** the residential style (**Yellow: bays**) has double yellows near its junctions and, along most stretches, parking bays (a dashed white edge a block out from the kerb), the rest single yellows. A grit bin stands near the end of some, a pillar box halfway along a few.
- **Cycle lanes:** **Cycle lanes: yes** on a road gives a red PTM2 bicycle lane along each kerb (a one-way road's left) inside a solid white line, a bike painted every 40 blocks, and at traffic lights an advanced stop line with a bike box in front of the traffic. Some towns' main roads get them.
- **One-way streets:** arrows down the lane every 45 blocks and no entry signs where they come out. A town makes some of its back streets that join two others one way (parking both sides).
- **High street furniture:** litter bins, benches, planters and cycle stands along the kerb, with a pillar box and a phone box now and then.

Markings are PTM2's own blocks (white, and yellow for the kerb lines), so PTM2 recognises them, and UK style: hazard lines (long dashes) approaching junctions, solid up to stop lines, and yellow lines that follow the kerb round corners (or, with kerbs turned off, the edge of the road). Pavements use PTM2's sidewalk blocks by default, so PTM2's pedestrians spawn and walk on them; the paving slab and block paving surfaces work the same way. Anything the planner, Town Builder or prefabs put on top of a pavement (a lamp post, a wall) stops pedestrians spawning under it.

Roads are levelled into the ground: hills are cut through and dips built up with a smooth gradient (no steeper than 1 in 10, in half-block steps), junctions are flat, and the ground either side is sloped to meet the road. Trees in the way are cleared. Set PTM2 to left-hand traffic so its AI cars use the left lane: on a PTM2 **Computer**, open **Traffic** and set **Left traffic** to **Yes**. If it's set to the right when you build, the builder tells you in chat.

**AI traffic:** every road you build gets PTM2 traffic points down the middle of each lane, already joined up, so PTM2's cars spawn and drive on them straight away. They keep left, carry on through bends, turn left and right at junctions (left from the left lane, right from the right lane on wider roads), go round roundabouts clockwise to every exit, merge onto and off roads from slip roads, and turn round at dead ends. Lanes stop at the edge of a junction (not in its middle), so every turn starts ahead of the car, never a loop back, and every lane has a way in and a way on. Give way junctions and roundabouts get a PTM2 junction area too, so cars take turns through them (and know a roundabout when they reach one) and never appear in the middle of one. Building onto roads you built before joins the new points onto the old ones. Hold PTM2's traffic point item to see them and their links, and change any of them by hand as usual. If PTM2 is set to drive on the right in a world, the points are turned round to suit, and switching PTM2 to left-hand traffic afterwards turns them back.

### Upgrading an old build (Block swap)

Worlds brought up from older versions lose their modded blocks: roads come back as coal and carpet, pavements as concrete. The Road Planner's **Swap** mode swaps them over a whole area at once:

- Drag a box over part of the old build (up to 256 x 256). It lists every block in it with how many there are. **Look at: open ground** takes in roads, pavements and anything thin on them (carpet markings, post bases) but not buildings, so a block used both in the ground and in walls only changes in the ground; **everything** takes in the buildings too.
- Click the arrow under a block to pick what it becomes: suggestions first (coal and dark concrete to tarmac, grey concrete and stone to paving slabs, red to red tarmac or block paving, carpet markings removed), then *remove*. Or click it and type any block's name. **Suggested** picks the first suggestion for every block that has one.
- **Swap** does it, keeping stairs and slabs turned the way they were; the map updates straight away. **Undo swap** puts back the last swap (the last 5 are kept). The box is remembered next time you open the planner.

Follow the old roads (above) to rebuild them with proper markings and kerbs, and swap the rest of the ground.

### Real maps (OpenStreetMap import)

Build a real place without measuring: the Road Planner's **Map** mode (the Map button, or M) brings in a real area's roads and buildings from OpenStreetMap.

**Fetch it in game:** in Map mode type a place (a town, a street, a postcode, `lat, lon`, or paste a Google Maps or openstreetmap.org link), pick the **Area** (400 m, 800 m, 1.5 km or 3 km across) and press **Download** (or Enter). Or press **Pick on a map...**: OpenStreetMap's map opens with the area as a yellow box in the middle; drag the map under the box, scroll to zoom, type a place and press **Go** to jump there, choose the **Area**, and press **Download this area**. (Its map pictures come from OpenStreetMap's tile server and are kept in `osm_maps/tiles` for a week.) The planner finds the place with OpenStreetMap's search (UK first), downloads its roads, buildings and bus stops from the Overpass API, saves them in the `osm_maps` folder (so it's there next time) and imports it at the middle of the view, ready to drag into place. This is the one thing that goes online, and only when you press Download; both services are free and ask for fair use, so fetch an area at a time. A 3 km city centre can take a minute or two.

**Sections: build a big area a bit at a time.** A map comes in as a section (the area you downloaded, 400 m across to start with, or the area of your file), and the planner remembers where on Earth it is. On the Map panel, **Extend north / south / west / east** downloads the next section that way (next to the section the middle of the view is in) from OpenStreetMap, with its real heights in England, and brings in its roads, joined to the map's where they cross the edge (a road reaching the edge of a section is left open there until the next section joins it), with its crossings, bus stops, buildings and the rest; Build builds it. It works whenever: before or after building, and after saving and coming back to the world (it's kept in the planner). Each section is saved as its own file beside the first (`name_1_0.osm` and so on), and the planner draws them as boxes. A whole town a section at a time is much lighter than one huge download.

**Real heights (England):** in England, Download then fetches the Environment Agency's LIDAR survey of the same area: laser-measured heights of every roof and of the ground under it, a metre apart (two metres apart for a 3 km map). They're saved beside the map (`<map>.osm.lidar`), so it's only fetched once. Every building is measured from them: its real height (walls up to the eaves) and, for anything up to about 600 m², whether its roof is pitched or flat. A house gets its real eaves and a pitched roof, a 1960s office block its real flat-roofed height, a church or shopping centre its real wall height with the roof left to what it is. Buildings the survey doesn't cover (outside England, or ones built since) keep the usual guess from their number of floors, and a roof shape written in the map data still wins. For a map you already have, **Real heights: fetch** on the Map panel fetches them; it reads **Real heights: in use** once they're there. **Buildings the map hasn't got:** OpenStreetMap is missing whole streets of houses in places, and the survey sees every building, so with real heights the import adds each one it finds that the map hasn't got, at its measured size and place and with its real height and roof: anything standing 2.5 m or more that's roof-like (flat, or sloping evenly; trees are rough and are left out), squared up to its walls (a rectangle, or stepped for an L or a T), and not on a road, path, railway, car park or yard (so not a bus, a lorry or a bridge) or on a building the map has. A house joined to the next one comes in as one block with it (a pair of semis, a terrace), and is roofed and built as one, as a terrace mapped as one is. They show with the map's buildings on the planner. The survey's service is free and sometimes slow, so a 1.5 km map takes about half a minute; if it doesn't answer, the map still imports without them, and you can press **Real heights: fetch** later.

**Or by hand:**

1. On [openstreetmap.org](https://www.openstreetmap.org), find the area, press **Export**, and save the `.osm` file (the Export button handles a town centre or neighbourhood at a time).
2. Put it in the `osm_maps` folder in your game folder (the planner's **Open folder** button opens it).
3. Open the planner, move the map so its middle is where the middle of the real area should go, choose **Map** and click the file.
4. **Drag it into place:** the imported map shows on the planner map straight away (its roads, building outlines and a yellow box round all of it) and nothing's built yet. With **Drag map: on** (the default), hold the left button anywhere on the map and drag: the roads, outlines and preview move with the mouse and drop where you let go (it's moved as it is, so even a big map drops straight away). **Bring here** moves it to the middle of the view. Once any of it's built it stays put (Undo the build to move it again). Turn **Drag map** off to measure.

- **Scale:** 1.8 blocks to a metre, so a real 3.3 m lane is one of the planner's 6-block lanes and real roads come out the size of your roads. Buildings and distances use the same scale, so everything lines up. Change it with Scale - and +.
- **Roads** come in as ordinary planner roads you can edit, in the nearest UK style (main road, wide main road, residential, one-way, each side of a dual carriageway, slip roads) with the lane count from the map, the same width all along each street (OpenStreetMap splits streets into many pieces; a street no longer narrows and widens with them, and a one-way stretch of a two-way street keeps its width). Where the map draws a road's two sides as two one-way roads close together (a road split round an island coming up to a roundabout, or a dual carriageway with a narrow middle), they become one two-way road down the middle, in the street's own style, with the roads that joined either side joining it, so they no longer lie over each other with their lines across each other's lanes (sides far enough apart to have room between them stay as two roads). Roundabouts and mini roundabouts become those junctions; traffic lights go on the junction they're for, even where they're mapped on the way into it (as they are in the UK). **Crossings** go where they're mapped: zebras (stripes, zig-zags, Belisha beacons), crossings with lights (studs, stop lines each way, zig-zags, tactile paving, a signal head each way) and plain ones (dropped kerbs and tactile paving); one right by a junction is left to the junction. Pavements are widened or narrowed to meet the building fronts. The whole map comes in, however big. A map more than about 1,400 blocks across is previewed a part at a time, round the middle of the planner's **view** (the preview follows the view as you pan; the rest of its roads show as lines), and built a part at a time: one press of **Build** builds all of it, every part one after another (about 780 blocks square each), starting round the middle of the view and working outwards, wherever you are (you can put the planner away; it's kept up to date as each part's done). Ground that's never been generated is made first, a few chunks at a time in the background ("Getting the ground ready"), so the game keeps going while it is; while the roads go down the server is busy, so things move slowly round you until it's done. Roads that cross from one part to the next join up. If a part can't be built, it says where and why in chat and carries on with the rest. A planner holds up to 512 KB of plan, which is a good few kilometres of town; if a map is bigger than that, the planner says so when you import it.
- **Buildings** show as orange outlines on the planner map, and in the world (at their real size, and their real height where there are LIDAR heights, else from their number of floors) while you hold the planner, to build over. **Guides in world** turns that off. If the buildings sit a little off the roads in the map data, **Nudge** them into line.
- **Bus stops** on the map (bus stop points, or bus platforms) come in as the planner's own bus stops, by the road nearest each on the side they're on, with their real names: the yellow box, flag, shelter, PTM2 transport point and PTM2 stop, as with any other.
- **Building them:** set **Buildings: build them** and **Build** also builds all the map's buildings, each from its outline, part by part with the roads, then any far from a road (up to 60,000 buildings, 8 MB of them; if a map has more, the planner says so and builds the ones round the view):
  - **Walls:** brick, render or stone, sitting level with the ground.
  - **Windows** storey by storey, and a **front door** on the side nearest a road.
  - **Floors** inside.
  - **Roofs:** houses get a hipped tiled roof with a chimney. Houses joined wall to wall share one roof, so a terrace is roofed as one row. Shops, offices, flats, schools and sheds get a flat roof behind a parapet. With real heights, a building measured as pitched gets a pitched roof and one measured as flat a flat one, whatever it is; and a pitched roof is built in the real one's shape, measured every couple of blocks: its ridges, hips and gable ends where they really are, lower roofs over back extensions and bays, and church towers and the like standing up out of the roof, walled up from it. (A tree hanging over a roof can read as roof; a house's roof is kept to 9 m above its eaves so a tree can't make a tower of it.)
  - What each building is comes from the map (house, terrace, retail, industrial, church and so on). Where the map just says "building", it goes by the building's size. Where the map says what it's built of (`building:material`: brick, stone, render, concrete, timber; `roof:material`: tiles, slate, concrete), it's built of that.
  - **Car parks** (supermarkets', shops', stations' and the rest: anything mapped as a surface car park) are laid level as tarmac. Where their aisles are mapped (as they usually are at supermarkets and retail parks), each aisle gets its bays down both sides, square to it, the way the real one's laid out, with lamp posts behind them; an aisle mapped without its car park gets its bays all the same. A car park without aisles is marked out along its longest side (three blocks a bay, two rows back to back, then an aisle), with a way round inside its edge.
  - **Retail parks and estates:** their ground between the buildings, car parks and grass is tarmac (an industrial estate's a concrete yard).
  - **Shop fronts:** every shop, café, restaurant, takeaway, pub, bank and the like mapped in a building (or the building mapped as one) gets its sign over its stretch of the street front, with its real name (Sainsbury's, McDonald's, a nail bar, a corner shop, a tyre place...) in colours for its kind; a named unit on a retail park or an estate gets its name up too.
  - **Petrol stations:** the forecourt is laid in concrete; the canopy (mapped as a roof) is built as a roof on posts at its real height (5 blocks at least), lit underneath and open at the sides, with fuel pumps between the posts; the kiosk is built like any shop. A petrol station mapped only as a point gets nothing.
  - A building mapped only as "a building" with a shop or café in it (a supermarket, say) is built as a shop, with shop windows.
  - **Everything else on the map** comes too, built after the buildings and roads:
    - **Water:** lakes, ponds and reservoirs dug in (level with the lowest of their shore, so they stay in); rivers, streams, canals and ditches cut into the ground at their width (a river's mapped width where it has one).
    - **Green:** parks, gardens, grass, playing fields, village greens and cemeteries grassed over, with a tree now and then; woods planted with trees close together; sports pitches levelled with a white touchline; pedestrian areas and town squares in block paving.
    - **Paths:** footpaths (paving slabs), cycle paths (tarmac) and country paths, tracks and bridleways (dirt), at their width, following the ground; pavements drawn beside roads are left to the road, and anything on a bridge or in a tunnel is left out.
    - **Edges:** hedges, fences (palisade where the map says metal) and garden walls.
    - **Trees and street furniture:** every tree mapped (one of the Town Builder's trees), rows of trees, street lamps, benches, bins, pillar boxes, phone boxes, bollards and bike stands.
    - On the planner map they show in colour: buildings orange, water blue, green spaces green, woods and trees dark green, car parks and squares grey, paths tan.
  - Anything over a road or pavement is left out.
  - Built buildings drop out of the orange guides, and pressing Build there again doesn't build them twice. **Undo build** takes them away with the roads.
  - Buildings over 250 blocks across are skipped. The insides are empty floors with no stairs between them.
- **Measure:** in Map mode click two points to see the distance in blocks and in real metres, to check against Google Maps.

Darts caller voice: made with Piper (rhasspy/piper, MIT) and its en_GB northern_english_male voice, trained on the Open SLR 83 dataset (CC BY-SA 4.0); the lines are in `assets/ptmuk/sounds/darts` and are made by `tools/darts_caller_voice.py`.

Map data © OpenStreetMap contributors (ODbL). Heights: Environment Agency LIDAR Composite DSM and DTM, © Environment Agency copyright and/or database right, Open Government Licence v3.0. The import itself only reads the files in `osm_maps`; only **Download** and **Real heights: fetch** go online (to nominatim.openstreetmap.org, an Overpass API server and environment.data.gov.uk).

### Site planners: car parks, retail parks, drive-thrus, shop parades and whole towns

The Road Planner's **Sites** mode (the Sites button, or Q) lays out whole sites. Drag out a rectangle on the map, pick what it is in the panel, and it's laid out to fit, shown on the map with everything else. Drag a site to move it or a corner to resize it. End a road on a site's edge and that becomes its way in (any number of them); the side the widest road reaches is the road side, or set it yourself. **Build** builds the sites with the roads, and **Undo build** takes them away again.

- **Car park:** UK-sized bays (3 wide, 5 deep) in rows with 6-block aisles, cross aisles joining the rows, kerbed islands with trees and lamp posts at the row ends, a planted verge with trees round the edge, a blue P sign at each way in and pay and display machines. Wider bays nearest the way in for **disabled drivers**, **parents with children** and **electric cars** (with a charger at each), each with its symbol painted on. Choose how many of each, whether the bays face the road or run along it (or let it fit the most), trees (none, at the row ends, or lots) and lights.
- **Retail park:** a terrace of big shop units across the back (as many as fit, or choose 1 to 8, and how deep), glazed fronts with double doors, a white fascia with each shop's lit sign, clad sides and a flat roof, and inside checkouts and fittings for what each one sells (clothes, sports, beauty, homeware, pets, electricals, DIY or food). A canopy on tall steel masts runs along the shop fronts over a paved walkway with bollards, bins, benches and trolleys, and zebra crossings with tactile paving lead to each door from the car park in front. The shop names are made up and different at every retail park (TRAILHEAD, PEAK & PINE, GLOW, THREADS, NEST HOME, SPORTS ZONE, PAWS & CLAWS, SPARKS, TOOL TIME, FRESHWAYS, SOFA CITY and more), and you can rename the signs in game.
- **Shop parade:** fills the frontage with a row of the terraced high street units (chippy, pharmacy, coffee shop, newsagent, bakery, bookmakers, barber's and so on, each with its fit-out and a flat or office over it), side by side and facing the road, as many as fit (it needs about 22 deep). **Shuffle shops** changes the mix. Good for filling a gap in a high street, or rebuilding an old one.
- **Rows of houses and the like:** **Terraced houses** (Victorian and Georgian), **Semi-detached houses** (1930s and Edwardian), **Detached houses** (new-build, 1930s and bungalows) and **Church, pub and surgery** (with a library and a village hall) fill the frontage the same way, each with a garden round it. **Shuffle** changes the mix.
- **Town:** drag out a big area (at least 120 x 80; 400 x 260 makes a good small town) and choose what it has: a **main road** through it or just residential streets, a **high street** of shops in the middle, which **houses** (Victorian terraces, 1930s semis, detached, or a mix with terraces near the middle and detached at the edge) and a **church, pub, surgery** and so on at the ends of the high street. **Streets: natural** (the default) gives a British town: a high street that runs the long way through it, straight with a gentle bend now and then; side roads off it at right angles, some crossing it as crossroads; back streets off those that join up into blocks or stop as closes; and a few running out of town (ready to carry on). Streets run square to the world, so the shops and houses (which only turn in quarters) sit flush along them in rows, wall to wall right up to the corners, and every junction is square with tidy markings. Rows are filled as exactly as the buildings' widths allow: shops and terraces wall to wall, semis and detached houses with their side gardens and drives shared out between them, and a privet hedge round the gardens. **Streets: grid** gives the tidier plan: the main road the long way, side streets either side and cross streets about every 120 blocks. **Kerbs: no** leaves the kerbs off all its roads (the yellow lines follow the edge of the road). The crossroads in the middle of the high street gets **traffic lights**. A **big town** (a main road 600 blocks or more) gets lights at all its high street crossroads and where its busiest side roads join, spaced well apart, **mini roundabouts** where back streets cross, its long roads in from out of town as proper main roads, and more back streets off back streets, so it fills right out to its edges. **Lay out the town** turns it into ordinary roads and rows of shops or houses along them; the rest of the town becomes a **green space**, so the ground between and behind the buildings is grass, level with them, with trees (oak, lime, plane, birch and cherry) wherever it opens out. Every street gets a made-up British name (the main road is High Street), and the names go on the map when it's built. Change anything you like before you **Build**, or **Undo** to try another layout.
- **Districts:** say what goes where. Pick **New site: District**, choose its **Kind**, and drag out a box or (with **Shape: draw round it**) draw round an area. Draw as many as you like side by side (a high street here, houses there, shopping in the corner): you don't need a town round them. Select any of them and **Lay out the town**, or just press **Build**: districts drawn next to each other (gaps up to 24 blocks are filled in) become one town shaped to them, and the streets are laid out across them all together. Districts drawn inside a Town site lay out that town instead, and anywhere in it without a district gets the town's own choices. **Build** lays out any towns and districts you haven't yet before it builds (Undo in the planner takes the layout back).
  - **High street:** shops along all its streets, in the high street road style, with the church, pub and surgery at its edges. The main road runs through it (unless you draw a main road district), and with a high street drawn the middle of the main road isn't one unless you draw it there.
  - **Houses:** only houses along its streets: Victorian terraces, 1930s semis, detached, or a mix.
  - **Main road:** the town's main road runs through it (bending over to it), and its streets are main roads.
  - **Shopping:** a retail park and its car park, with a road in from the nearest street.
  - **Park:** grass and trees; no streets or buildings.
  - **Motorway junction:** a dual carriageway across it with a roundabout, and a main road from the roundabout to the town. Draw it at the edge of town: the dual carriageway runs out to that edge, ready to carry on to a motorway, and stops at the roundabout on the town side.
  - **Bypass:** a dual carriageway the length of it, running out of town at both ends, with a roundabout about every 260 blocks and a main road from each into town. Draw it as a long strip down one side of the town. (To make one of its roundabouts a junction over it, select it and use **Motorway jn**.)
  Districts are tinted on the map by kind and aren't built themselves; once the town is laid out they've done their job and go.
- **Drawn town:** to fit a town to a shape instead of a box (round a river bend, between two old roads, an L round a park), pick **New site: Town**, set **Shape: draw round it**, and hold the left button and draw round where it goes; let go to close the outline. **Lay out the town** fills just that shape: the main road runs down the middle of it the long way, side streets reach into every part of it (arms and corners too), and nothing is built outside the line: no houses, roads, pavements or grass, only the usual few blocks of ground sloped to meet them at the edge. Click inside the shape to select it and drag it to move it; to change the shape, delete it and draw it again. A shape too narrow for a main road and houses either side (about 80 blocks across) says so and is left as it is.
- **Keep clear:** drag one out over a town before you lay it out (a park, a lake, a building you want to keep) and the town leaves it alone: no streets, houses or shops on it, and the builder doesn't touch the ground there. To leave out a single row afterwards, select it and **Delete site**; to add houses somewhere, drag out a Terraced, Semi-detached or Detached site there.
- **Green space:** grass, level with the roads and buildings round it, filling whatever they leave.
- **Drive-thru:** a brick restaurant with a glass front and its sign, a one-way lane round it (clockwise, so the order point and the pay and collect windows are on the driver's side) with arrows painted on, the menu board and order point on the island by the way in, picnic tables beside it, and a car park in front. Inside: tables, the counter with tills, menu boards and the kitchen with fryers. Pick from four made-up names (BUN & GONE, BEAN THERE, CLUCK SHACK, DOUGH TO GO).

A site that's too small for a retail park or drive-thru is laid out as a car park and the planner says so. Sites sit level at the height of the ground under them (or raise and lower them), and roads that reach them meet them level. The bay markings (disabled, parent and child, EV) are also blocks of their own in the street furniture tab.

### Home furniture

In the **UK Home Furniture** tab, all drawn for this mod:

- **Living room:** sofas in grey, navy, green, brown leather and cream. Put seats side by side and they join into one long sofa, with arms only at the ends; a single seat is an armchair. Also a coffee table, a TV unit, a flat screen TV, a floor lamp, a table lamp, a ceiling pendant light, a bookcase, an electric fire with a marble mantel, a radiator, a house plant, a dining table (tables side by side join into one long table) and dining chairs.
- **Kitchen** (white or oak): a cupboard, drawers, a sink (a real stainless bowl let into the worktop, a drainer and a swan-neck mixer tap), an oven and hob (steel control strip with knobs and a clock, a black glass door with a bar handle, a ceramic hob), and a wall cupboard, all with 3D handles. Also a fridge freezer, a washing machine, a microwave, a kettle and a toaster.
- **Bathroom:** a close-coupled toilet, a pedestal basin with a proper bowl and mixer tap, a fitted bath (two blocks long) with a real tub, deck mixer and sloped back, a walk-in shower, a heated towel rail and a mirror cabinet.
- **Bedroom and study** (oak or white): a wardrobe, a chest of drawers and a bedside table. Also a desk, an office chair and a computer.
- **On the walls:** framed pictures (rolling hills, the seaside, flowers in a vase and colour blocks, all made up), a wall clock, a wall mirror, coat hooks with coats on, and curtains (cream, red, blue or green) to hang beside a window.

What they do:
- **Sit:** right-click a sofa, chair, toilet or bath to sit down, and sneak to get up.
- **Store things:** cupboards, drawers, the wardrobe, the fridge, the bedside table, the desk, the TV unit and the cabinet hold items like a chest (the wardrobe holds as much as a double chest).
- **Cook:** the oven and the microwave cook food like a smoker, on mains power: put food in and they switch themselves on, no fuel needed. The hob rings glow red and the oven window lights up while it's cooking.
- **Switch on:** right-click the TV (it shows made-up programmes), lamps, the fire, the computer, the washing machine, the kettle, the toaster and the shower to switch them on. Lamps and the fire light the room. The kettle, toaster, washing machine and shower switch themselves off after a while.
- **Taps:** the sink and basin run water, and fill an empty bucket or glass bottle. Click the sink's worktop for the tap and its doors for the cupboard. Sneak and right-click the bath to run it full (sneak and right-click again to pull the plug), or the toilet to flush it.
- **Tabletop things** (TV, lamps, kettle, toaster, microwave, computer, plant) sit down onto whatever they're placed on: a TV on its unit, a kettle on the worktop, a lamp on a bedside table.

The prefab houses, flats, shops and offices are furnished with these. Every home in them (houses, flats, and the flats over shops, pubs and takeaways) is dressed room by room: what's in a room says what it is, and it gets what such a room is missing along its free walls: bedside tables and a lamp, a chest of drawers, a basin, mirror cabinet and towel rail by the bath, a washing machine, kettle, toaster and microwave in the kitchen, a coffee table, lamp, plant and pictures in the living room, a radiator under the window, coat hooks by the front door, a clock, curtains beside the windows and a light in the ceiling, never in front of a door, a piece of furniture or the stairs. Floors that used to be left empty are fitted out first: the storeys of the tower blocks, slab block, mansion flats and apartments are divided by partition walls (each with a doorway) into flats with a kitchen, a sofa and TV, a bed and a bathroom; the flats over the high street parade, the cafe pair and the corner pub have their rooms; the pound shop has offices upstairs, and the office blocks have desks with computers.

### Shop and commercial fittings

In the **UK Shop & Commercial Fittings** tab, for fitting out shops, cinemas, garages and restaurants anywhere:

- **Supermarket:** double-sided shelving two blocks high (groceries, drinks, household, snacks, DIY, games, pharmacy, newsagent), a chiller cabinet, an upright freezer, a chest freezer, a fruit and veg stand, a two-block checkout with belt, scanner, till, card reader and lane light, a self-checkout, a shopping trolley, a till, a cash machine (set it into a wall), pallet racking, a clothes rail and a garden centre plant bench. Shelves, chillers, freezers and racking store items.
- **Cinema:** red and blue cinema seats (sit in them), a popcorn machine (switch it on), pick and mix, a drinks dispenser, a ticket machine, a projector and lit poster cases for five made-up films.
- **Garage and fast food:** a car lift post, a tool chest (stores items), a stack of tyres, an oil drum, a deep fat fryer (switch it on to lower the baskets), a two-block lit menu board and a drive-thru order point.
- **Pubs, bars and clubs:** beer pumps, back bar shelves of optics and bottles, bar stools (sit on them), a pool table (two blocks), a dartboard, a fruit machine (switch it on and the reels spin), a bottle fridge, DJ decks and a light-up dance floor.
- **Cafes and takeaways:** a coffee machine, a cake display counter, a pizza oven (cooks like the home oven) and a doner kebab grill.
- **Barber's and gym:** a barber's chair, a treadmill and a weight bench.
- **Outside a shop or pub:** a burglar alarm box, a downpipe (stack them up a wall), an air conditioning unit, a satellite dish, a roller shutter box (they join up across a shop window), a coach lantern (switch it on), a hanging basket, a chalked A-board, a forecourt feather flag, a garden parasol and a picnic bench (two blocks; sit on it). Wall pieces go on the space in front of a wall, facing you.
- More shelving stock: games, pharmacy and newsagent.

All the packaging, films and menus are made up; no real brands.

### Map, road names and directions

Press **M** for the map, a bit like the one on a phone. It fills itself in from everywhere you've been (and keeps up as you build), saved on your computer per world. Drag to move, scroll to zoom.

- **Minimap** in the top right corner: the way you're facing is up, with the name of the road you're on underneath. Turn it off or on from the map.
- **Pins:** right-click the map and **Drop a pin here**, and name it.
- **Places:** shops (from their shop signs, named as the sign says) and petrol stations (from their price signs). From PTM2: its stations and bus stops, car parks (with how full they are), its districts as area names, congestion zones in red, and the buses (red, with their route number when you zoom in) and cars on the move.
- **Road names:** right-click a road and **Name this road** (creative mode). **Clear road names here** takes the names off every road within 128 blocks of where you clicked. Names don't outlive their roads: undoing a road build takes its names off again, and a named road whose ground has gone back to grass, dirt, sand or stone (a test town cleared away) drops off the map once you're near enough for that ground to be loaded. A **Street Nameplate** (street furniture tab) does it in survival too: put it on a wall, or on the ground for one on two legs, write the street name and, if you like, the district and postcode under it (red, London style, or black), and it names the road beside it. Put one down by a named road and it takes that road's name; by an unnamed one it picks a British street name (Station Road, Church Lane, Victoria Avenue and so on) and names the road with it, and you can change it whenever you like. Roads built in the Road Planner from a real map keep their OpenStreetMap names.
- **Search** for a shop, stop, road, area or pin, then **Directions**. Or right-click anywhere and **Directions to here**.
- **Directions:** a blue route along the roads (tarmac and PTM2's roads), on the map and the minimap, and the next turn across the top of the screen: "In 40 blocks, turn right onto Broadway". Go off the route and it works out a new one; get there and it says you've arrived. With no road there, it points the way as the crow flies. Routes are worked out by the server a slice at a time, reading roads straight from the save, so they don't stall the game.

### Town Builder

The **Town Builder** (UK Buildings tab, creative mode) puts down trees, bushes, hedges and street furniture. Sneak + right-click (or right-click the sky) to choose; right-click to put it down, from up to 128 blocks away. **Undo last** in the same screen takes back your last ten goes.

- **Trees:** London plane, English oak, lime, silver birch, cherry blossom, Scots pine, holly and leylandii, in four sizes (young, semi-mature, mature, veteran) at the same scale as the buildings and roads, so a mature plane is about 28 blocks tall and a veteran about 40. They're built from ordinary logs and leaves (the leaves don't decay). Right-click the ground to plant one; right-click a tree you planted to grow it a size bigger. **Scatter a few** plants a handful round the spot, on grass and earth, some smaller.
- **Bushes and hedges:** box balls, flowering shrubs and laurel bushes (plant or scatter, as trees); privet, beech and conifer hedges from low to a tall screen: right-click where the hedge starts, then where it ends.
- **Street furniture:** wooden and metal benches, litter and dog waste bins, cast iron and steel bollards, cycle stands, brick planters, flower troughs, street lights (LED or the old orange ones), heritage lamp posts with one or three lanterns, black guard rail, pillar boxes and grit bins. Right-click where the row starts, then where it ends (the same spot for just one): it puts them along the line, evenly spaced (set how far apart), each facing the road (the side with tarmac, or else the side a kerb lower). Guard rail runs the whole way.

### Interior Designer

Fit out an empty room in one click. Take the **Interior Designer** (UK Buildings tab, creative mode), right-click the floor of a room, and pick what the room is:

- **Shops:** convenience store, newsagent, pharmacy, game shop (shelving round the walls, back-to-back aisles across the middle, chillers and freezers along the back of a convenience store, and a counter with a till by the door, with room behind it for the staff) and clothes shop (rails round the walls and across the floor, a till counter at the back).
- **Eating and drinking:** cafe (a back counter with a coffee machine, cake displays and a till, and tables for two), restaurant (tables for four), takeaway (fryers and a pizza oven at the back, a serving counter in front of them, stools for waiting) and pub or bar (a back bar, a bar with beer pumps and stools, fruit machines and tables).
- **Work:** office (rows of desks with computers and chairs, bookcases, plants).
- **Home:** living room (a sofa, coffee table, TV facing it, floor lamp, bookcases, radiators under the windows), bedroom (a bed with bedside tables, wardrobes and drawers), kitchen (fitted units round the walls with a sink under the window, oven, washing machine, fridge freezer, kettle, microwave and toaster, and a table) and bathroom (a bath, toilet, basin and towel rail).

The room is everything you can walk to from where you clicked, indoors, up to its walls and doors (up to 40 x 40). An open doorway onto the street ends it too, and the door to the street counts as the front. Doorways are kept clear, tall things stay out of the windows, and furniture already in the room is cleared out first, so you can try another kind of room. Right-click the air and press **Undo last room** to put the room back as it was (the last five rooms).

### Building blocks

In the **UK Buildings** tab, each material as a full block, a slab and stairs:

- **Paving:** concrete paving slabs, red and grey block paving, buff and red blister tactile paving, corduroy tactile paving, granite setts, concrete kerb. The paving slabs, block paving and tactile paving (blocks and slabs) are PTM2 walkable floor, so PTM2's pedestrians spawn and walk on them like PTM2's own sidewalks.
- **Tarmac:** standard and red (bus and cycle lanes).
- **Walls:** red brick, London stock brick, blue engineering brick, pebbledash, white render, Portland stone, green and burgundy glazed faience tiles (pub and shop fronts).
- **Roofs:** Welsh slate, clay tiles, concrete tiles, thatch.
- **Windows** that join up like glass panes: white UPVC, sash, Georgian, leaded lights, shop window, office glazing, grey-framed.
- **Garage doors:** up-and-over doors in white steel, oak boards or painted green. Fill an opening with panels (placed from outside so they all face out); right-click any panel, or give one a redstone signal, and the whole door swings up flat under the lintel, leaving the opening clear to drive a car in. Every prefab garage uses them.
- **Shop Sign:** a fascia board for over a shop front. Boards placed side by side make one sign, with the name centred across them. Right-click to set the name, a second line, the board and letter colours and whether it's lit at night.

### Petrol station

In the **UK Street Furniture** tab:

- **Fuel Price Sign:** the tall price totem by the forecourt entrance. Right-click it to change:
  - the name at the top and its logo
  - the sign colour, the name colour, and the colour of the price digits (amber, red, green, white or blue)
  - four fuels, each with its name, a coloured plate and a price on LED digits
  - a line of extras at the bottom (shop, car wash and so on); put a `|` where it should split onto two lines
  - whether it lights up at night

  It shows the same thing on both sides.
- **Your own logos:** the sign comes with eight made-up logos. To use your own design (a real brand you want in your world, for example), save it as a PNG file in `.minecraft/ptmuk/images/`, then pick it with the sign's **Logo** button; the **Images folder** button opens the folder for you. Pictures can be up to 2048 pixels on each side and 8 MB, and transparent backgrounds work. The sign only saves the file's name, so on a server everyone who wants to see the logo needs the same file in their own images folder; anyone without it just sees the brand name.
- **Display Cars** (red, white, black, silver, blue, grey): a made-up five-door hatchback about the size of PTM2's cars, for showrooms, forecourts and car parks. Its block is the middle of the car: it reaches about two and a half blocks each way and a block each side, its nose towards you. It's for show (you can't drive it), and it's only solid over the middle of its length.
- **Automatic Car Wash:** place it on the floor in the middle of the wash bay, facing you; the bay needs about 5 by 9 blocks of space. It starts by itself when a PTM2 vehicle, a minecart, a boat or a player comes into the bay, or when you right-click it or give it a redstone pulse. The wash takes about 22 seconds: a gantry with spinning brushes runs over the car spraying water, comes back drying it, then the board tells you to drive out. The board on the gantry shows what it's doing (DRIVE IN, STOP - ENGINE OFF, WASHING, RINSING, DRYING, PLEASE EXIT).
- **Fuel Pump** with a display and nozzles on both sides, and an **Air & Water Machine**.

The **petrol station** prefab (Prefab Tool, **Other** tab) has all of these set up together.

### Road signs

In the **UK Road Signs** tab, mounted on poles with clamps like the signal heads:

- **Speed limits:** 20 to 70, and national speed limit.
- **Regulatory:** no entry, give way, stop, one way, keep left, mini roundabout.
- **Roundabout chevron board.**
- **Speed camera** sign.
- **Parking:** parking, pay at machine, disabled parking.
- **Warnings:** traffic signals ahead, pedestrian crossing, children, roundabout ahead, road works.

### Direction signs (editable)

Also in **UK Road Signs**: direction signs you write yourself. Place one and right-click it to open the editor.

- **Colour scheme:**
  - Local (white)
  - Primary route (green, with yellow route numbers)
  - Motorway (blue)
  - Tourist (brown)
  - Temporary / diversion (yellow)
  - Street name plate

  You can change the scheme later in the editor.
- **Size:** 1–8 blocks wide and 1–6 blocks tall. The block you place is the bottom middle of the panel.
- **Junction diagram:** ahead, left, right, crossroads, T-junction, ahead + left/right, roundabout (3 or 4 arms), or 2–4 lane arrows for overhead signs. Or no diagram, for stacked destinations.
- **Text:** a header bar (e.g. *HANGMAN'S CROSSROADS*), the ahead destinations above the diagram, and left/right destinations beside it. One destination per line. In commands, `|` also starts a new line.
- **Route patches** inside the text:
  - `[A34]` gives a green patch with yellow numbers.
  - `{M1}` gives a blue motorway patch.
  - `<B1043>` gives a black-bordered white patch.
  - On green signs, plain A/B road numbers turn yellow automatically.
- **Legs:** galvanised posts reach down to the ground. Turn them off for wall-mounted signs, or for overhead signs hung from a gantry beam, which get hanger brackets instead.

The text uses a Transport-style typeface (bundled DejaVu Sans), heavy for black-on-white and medium for white-on-colour, as on real UK signs.

### Motorway gantries

In the **UK Motorway** tab:

- **Gantry beam:** a box-truss beam with a maintenance walkway. It runs across the way you're looking when you place it.
- **Gantry leg:** a lattice leg that gets a concrete plinth at the bottom.
- **Lane signal (MS4):** hangs under the beam, one per lane.
  - Right-click to change the whole gantry at once: blank, 70, 60, 50, 40, 30, 20 in a red ring, end of restriction, red X, move left/right arrows, QUEUE, FOG.
  - Sneak + right-click changes just that lane, e.g. to close it with a red X.
  - A redstone signal shows a red X.
  - Amber lanterns flash in pairs for speeds and warnings; red lamps flash with the red X.
  - The dot-matrix pictures are baked into the block textures, so they show in Distant Horizons too.
- **Variable message sign:** right-click to write up to three lines of amber dot-matrix text. You can set its width (2–8 blocks), turn the flashing amber lanterns on or off, and pick from preset messages.
- **Overhead direction signs:** use a blue motorway direction sign with *lane arrows*, legs off, and hang it under the beam.

### Power lines

In the **UK Power** tab, each builder places a whole tower made of real blocks, so towers show up in **Distant Horizons**' LODs. The line runs the way you're facing.

- **400 kV suspension pylon:** about 46 blocks tall, 3 cross-arms per side, glass insulator strings, twin conductors.
- **400 kV tension pylon:** heavier, for angles. Insulator strings run along the line, with jumper loops.
- **400 kV terminal pylon:** the line ends here and comes down to cable sealing ends on a platform.
- **132 kV pylon:** the smaller lattice tower.
- **T-pylon:** a white tubular mast with diamond "earring" insulators.
- **11 kV wooden pole** and **33 kV H pole.**

Breaking any part removes the whole tower. In survival you get the builder back.

**Overhead Line Tool:** right-click a tower, then the next one, to string the conductors between them. Spans can be up to 256 blocks. Each conductor connects to its partner on the other tower, with a realistic sag; 400 kV lines are drawn as twin bundles, plus the earth wire. Sneak + right-click a tower to take down its spans. The wires are drawn by the client, so LOD mods (Distant Horizons, Voxy) don't show them beyond your normal render distance; the towers are real blocks, so those do. Wires, sign boards and LED displays draw the same way as chests and banners, so they work with Oculus shader packs (checked with BSL).

### Buses and cars

In the **UK Buses & Cars** tab. These are PTM2 vehicles, so they drive, take routes and carry passengers like PTM2's own:

- **Alexander ALX400** and **Alexander Dennis Enviro400** (London spec): dual door, red, with a Stagecoach-style interior.
- **Scania OmniCity** (London spec): dual door, red, 10.8 m long, with the OmniCity's flat front, round lamp clusters and upper deck engine louvre.
- **UK Double Decker**: the original stand-alone design.
- **Len Livery** versions of the ALX400 and Enviro400: red at the front fading to white at the back, with yellow and black stripes and music notes. To paint your own artwork on the white part, override `assets/ptmuk/textures/entity/bus/alx400_len.png` or `e400_len.png` in a resource pack. Also override the matching `_left.png` file, which is used with left-hand traffic on.
- **Kia K4 GT-Line S** (red), as a car.

With PTM2's left-hand traffic setting on, the buses have their doors on the left, as in the UK. All of them have:

- Working upper decks and stairs.
- Front doors whose two leaves swing into the bus, as on a London bus. The Enviro400 and OmniCity exit doors are plug doors that push out and slide along the side.
- Destination blinds (front, side and rear) and inside next-stop screens.
- Lights that glow at night.
- Working mirrors.
- A yellow card reader by the entrance.

### Fares and bus stop kit

- **Cube Card** (pay as you go):
  - Holds credit in PTM2 money. Right-click by a bus's yellow card reader to pay the fare, which is the world's PTM2 single ticket price.
  - Any tap within an hour of a paid one is free (a hopper fare).
  - Right-click anywhere else to see the balance.
- **Bus Pass**: free travel; every tap is accepted.
- PTM2's own **bank card** works contactless (the fare comes straight from the bank account). PTM2's **transport card** uses one of its rides.
- Taps work on the reader of any PTM2 vehicle with a validator, not only these buses.
- **Ticket & Top-up Machine**:
  - Right-click with a Cube Card to add ten fares of credit (sneak for one fare), paid from your PTM2 bank account.
  - Right-click with an empty hand for a new card.
- **Card Reader**: a stand-alone reader on a post. An accepted tap gives a one-second redstone pulse, for doors or gates.
- **Bus Countdown Sign**: a London-style live arrivals board. Place it inside or next to a PTM2 stop and it shows the next three buses from PTM2's own departures, plus the stop name and the time. It stands on a pole, or hangs from a shelter roof.
- **Road markings**: BUS STOP (yellow) and BUS LANE (white). They read for traffic coming from where you stood when placing them.
- **Road signs** (in the road signs tab): bus lane, buses only, bus stop clearway.

### Cash and cash machines

- **Notes and coins**: £50, £20, £10 and £5 notes and £2, £1, 50p, 20p, 10p, 5p, 2p and 1p coins (made-up designs in the UK's colours, the coins their real shapes and metals). They're worth PTM2 money (£1 is 1 of it): cash machines give them out of your PTM2 bank account and take them back in, and shops (coming next) take them and give change. Hover over a stack to see what it's worth.
- **Cash Machine** (the shop fittings' one, already in the mod's banks, supermarkets and shops, so every one built works): click it and you're stood at it: the bank's lit header (a made-up bank, a different one at different machines), the screen under its hood with four keys down each side, the steel keypad with CANCEL, CLEAR and ENTER, the card slot that flashes green when it wants your card, the receipt slot and the cash slot behind its shutter. Click the keys, slots and options, or type numbers, Enter, Backspace and Escape. It beeps, takes and gives back your card, counts the notes and opens the shutter.
  - Put your **PTM2 bank card** in (it has to be on you). The first time, choose a four-number PIN (twice); after that, enter it. Three wrong and the machine keeps your card until tomorrow.
  - **Cash withdrawal** (or with a receipt): £10, £20, £40, £60, £100, £200, £250 or another amount in £10s, up to £500 a day, in £20 and £10 notes, out of your PTM2 bank account. As at a real machine: take your card, then your cash.
  - **Balance** on screen or on a receipt; **Pay in cash** (all the notes and coins you have on you go into your account); **Change PIN**; **Return card**.
- **Receipts** (from cash machines, and from shops' tills) show what they say when you hover over them.

### Shops that work

If you disconnect while a paid order is cooking, speak to the same till or its shopkeeper when you return to collect your items and receipt.


Every shop's **till** (the counter till, or a supermarket **checkout**) has someone working it: a shopkeeper in their shop's uniform (supermarket green, corner shop hoodie, chippy whites, café apron, pub black, charity cardigan and lanyard, salon black, pharmacy white coat), with a name (look at them to see it), who looks at you and talks to you in chat. The shops in the mod's own buildings work as they are, ones built before this version too (their staff come in as you go near).

- **Which shop it is** is worked out from the fittings round the till and the shop's sign: a fryer is a chippy, beer pumps a pub, a coffee machine a café, a barber's chair a hairdresser, clothes rails a clothes shop (a charity shop if its sign says so: HOSPICE, RESCUE, CHARITY...), shelves a corner shop, a checkout a supermarket, and a sign with NAILS, PIZZA, KEBAB, PHARMACY and so on those. Each shop has its own prices, near the usual UK ones (a corner shop's dearer than a supermarket), ending in 5p or 9p.
- **Your own shops**: put a till (or checkout) in any building, with fittings round it. To choose the kind, its name or a different shopkeeper yourself, sneak and click the till with an empty hand.
- **Shelf shops** (supermarkets, corner shops, pharmacies): each morning the shelves, fridges, freezers and stands within reach of the till are filled with what goes on each, from nearly 100 things in their own (made-up) brands, each with a detailed picture of its packaging: Daleside milk, butter and yoghurt, Moorcroft cheddar, Butcher's Pride sausages and bacon in the chiller, Hearthstone bread, Brightway beans and soup, Sunrise Flakes, Brew Up tea and Orchard jam on the grocery shelves, loose fruit and veg on the stand, Bellissimo pizzas and Captain's Catch fish fingers in the freezer, Crunch Co crisps (three flavours), Velvet chocolate, Fizz Cola, Volt energy drinks, Harbour lager and Valley Ridge wine, Cosy toilet roll and PowerCell batteries, The Daily Chronicle and Lucky Stars scratchcards, Patch-It plasters and Brightsmile toothpaste... Each is priced and **not paid for**: you can't eat or use it yet. Take what you want (open the shelf), then **hand it over**: click the shopkeeper (or the till). They scan it all (beep, beep) and tell you the total. Then hold your **PTM2 bank card** (contactless) or **cash** and click them again: you get your things back, paid for, your change (in the fewest notes and coins) and a receipt. Sneak and click to change your mind. Walk out (under the open sky) with something you haven't paid for and the shop's alarm goes off.
- **Counter shops**: click the shopkeeper and order from the menu board: a **chippy** (cod and chips, chips, battered sausage, curry sauce, mushy peas), **café** (tea, flat white, bacon roll, cheese toastie, cake), **pub** (a pint, steak pie and mash, crisps), **kebab shop**, **pizza takeaway**, **hairdresser** (haircut, beard trim, wash and blow-dry) and **nail bar**. Pay them, and it's made while you wait (the fryer sizzles, the coffee brews, the pint's poured, the scissors snip). A **charity shop** or **clothes shop** has a different few things on its rails every day: books, records, knitted jumpers and wellies in all colours, pictures, candles.
- **Self-checkouts** (in supermarkets), as at the big chains, with the shopping kept in the machine (close its menu and nothing's lost): **scan** by clicking the self-checkout with a thing from the shop's shelves in your hand (beep: it goes in the bagging area), and **pay** by clicking it with your PTM2 bank card or some cash (change comes out); sneak and click with an empty hand to cancel (your things back). Its own screen, in the world, shows what you've scanned with the prices, the total and what to do next. Click it with an empty hand for its touch screen: **your basket** (click a thing to scan it) beside what's scanned, **Scan all**, **Look up item** for loose things without a barcode (fruit and veg, and the bakery's croissants and doughnuts: you're given them when you pay), **Enter code** (bananas are 4011, apples 4131), **Remove item** (a colleague approves it), bags, receipt or not, **Help**, then **Finish & Pay**: card (tap, up to £100, or insert it and put in your PIN), phone or watch, or cash. Now and then there's an *unexpected item in the bagging area*, and age-restricted things (energy drinks, lager, wine, painkillers) wait for a colleague's approval; the machine's screen shows that too. The colleague is the supermarket's shopkeeper: they walk over from their till, approve it and walk back (if they can't get there, or you've turned it off, it's approved from the till after a moment). To turn the walking over on or off, sneak and click the till with an empty hand: **Helps at self-checkouts**. One customer at a time: someone else is told to try the next one. Walk off for five minutes and your scanned things come back to you.
- **Darts** (in pubs): the **Dartboard** scores. Hold use with the **Darts** to draw back and steady your aim (about a second; sneaking steadies it more), and let go to throw; a dart thrown in a hurry flies wide. It sticks where it lands, and on the board it scores where it hits: the twenty numbers, trebles, doubles, the outer bull (25) and the bullseye (50). Each player plays **501**: three darts a visit, everyone near sees each dart and the totals (and what you require to finish), going under (or to 1, or to 0 off anything but a double or the bull) is **bust** and back to where the visit began, and checking out on a double is **game shot** and a new leg. Your darts come out of the board when your visit's done. Click the board to see where you are; sneak and click it with an empty hand for a new game. The scoring rings are a little wider than a real board's, so the trebles and doubles can be hit in the game.
- **Darts Caller** (a microphone on a stand): put one within 16 blocks of a board and it calls every visit out loud, in the style ("One hundred and eighty!", the big ones drawn out and rising), with "Game on", "Bust" and "Game shot". The voice is generated (Piper text to speech, northern English male voice; see below).
- **What you buy** is real food and drink (coffee and energy drinks put a spring in your step; a pint, lager or wine makes you a little wobbly; plasters and painkillers heal), and a **scratchcard** can be scratched (use it) for a prize: £2, £5, £20 or, once in a long while, £100.

## How it works with PTM2

The UK signals extend PTM2's own `TrafficLight` block, so as far as PTM2 is concerned they *are* PTM2 traffic lights:

- They're registered in PTM2's traffic storage when placed.
- PTM2's intersection controller switches them, so you set up intersections exactly as you do now with PTM2's tools.
- PTM2's AI cars stop and go for them like any PTM2 light.

PTM2 itself cycles red → yellow → green → flashing green → yellow → red. The addon shows a yellow that comes straight after red as **red + amber**, and a yellow after green as **amber only**. It shows the flashing green as steady green. The colour PTM2 stores, which is what the cars obey, is never changed.

Each head type copies the matching PTM2 light's settings: arrow heads act like PTM2's arrow lights, filter heads like its 4-light section lights, and cycle and pedestrian heads like its cycle and pedestrian lights. So they apply to the same lanes and road users.

Place them like PTM2 lights: against a PTM2 streetpost or wall, or free-standing.

## Building

Needs JDK 17. PTM2 is downloaded automatically from CurseMaven (it is MIT licensed) and is a required dependency at runtime.

```sh
./gradlew build                # mod jar in build/libs/
./gradlew runClient            # dev client with PTM2 loaded
./gradlew runGameTestServer    # automated in-game tests
./gradlew runClient -PwithShaders   # with Oculus + Embeddium (put a shader pack in run/shaderpacks)
```

### Models and textures

The signal models, blockstates and textures are generated by `tools/generate_assets.py` (needs Python 3, Pillow and numpy). The HD textures are painted procedurally by `tools/signal_textures.py`: 128 px lenses, faceplates, housings and 256 px boards. Hoods are rounded tubes built from rotated plates. Each head is split into parts: housing, board, and each lens on, off or flashing. `client/SignalModels.java` bakes every part once and combines them per block state, which keeps memory use low. Edit the script and re-run it rather than editing the generated JSON by hand:

```sh
pip install pillow numpy
python3 tools/generate_assets.py
```

The prefab buildings are designed in Python too: `tools/prefab_designs.py` (built from the parts in `tools/prefab_parts.py`) writes them as structure files in `data/ptmuk/structures/prefab/`, draws the catalogue pictures and generates `PrefabCatalog.java`. They are regenerated along with everything else by `generate_assets.py`.

## Roadmap ideas

- Speed cameras (Gatso, Truvelo, SPECS average-speed, HADECS) that detect PTM2 vehicles
- Belisha beacons and zebra crossings
