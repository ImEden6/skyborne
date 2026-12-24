# Skyborne Wings

Fifteen pairs of wings for Minecraft 1.21.1 on NeoForge. You wear them in the Curios back slot, so your chestplate stays on. They fly like an elytra that can also flap and hover, and each pair has its own model, animations, sounds and particles.

![Eight of the pairs in flight](.github/images/wings.png)

## The wings

All fifteen share one recipe. `R` is the material in the table, `P` is a phantom membrane and `F` is a feather. The same material repairs them in an anvil.

```
R P R
P F P
R   R
```

| Wings | Material | Wingspan |
|---|---|---|
| Aether | Copper ingot | 4.8 blocks |
| Angelic | Gold ingot | 5.5 blocks |
| Cyber | Nether quartz | 5.6 blocks |
| Dragon | Phantom membrane | 5.6 blocks |
| Fae | Amethyst shard | 3.1 blocks |
| Phoenix | Blaze powder | 5.8 blocks |
| Skeletal | Bone | 5.6 blocks |
| Void | Popped chorus fruit | 5.9 blocks |
| Hrmm | Emerald | 5.3 blocks |
| Hired Hens | Egg | 4.5 blocks |
| Barn Doors | Oak door | 3.4 blocks |
| Stubs | Feather | 1.4 blocks |
| Washing Day | String | 5.7 blocks |
| Puffers | Pufferfish | 4.1 blocks |
| Work in Progress | Scaffolding | 5.7 blocks |

The last seven pairs in the table are joke wings.

Wingspan is only how they look. They all fly the same.

## Flying

Take off like you would with an elytra, by pressing jump in mid-air.

- Press jump while gliding to flap. It pushes you forward and up, and costs stamina.
- Slow down and hold jump to hover until your stamina runs out.
- Look down to build speed, then look up to turn it into height.
- Wings don't work in water or lava.

The feathers above your hunger bar are your stamina. It comes back slowly in the air and much faster on the ground. A row of flames shows up above the feathers when your wings are overheating.

![Feathers and flames above the hunger bar](.github/images/stamina.png)

Wings lose 1 durability per second of flight, about 7 minutes from new. At 1 durability they won't fly until you repair them, but they never break. They take Unbreaking and Mending. Servers can change the wear rate or turn durability loss off.

Don't stay above Y 200 in the Overworld in daylight. After about 10 seconds the wings overheat, lose durability and set you on fire. Dragon and Phoenix wings won't burn you, but they still take the damage. To make wings overheat in other dimensions, add their dimension types to the `skyborne_wings:overheats` tag in a data pack.

The more you fly a pair, the faster stamina comes back with it. The mood in the tooltip shows how far along it is.

## Making them your own

- Craft wings with dye to colour them. Use them on a water cauldron to wash it off.
- Craft two different pairs together to mix them. You keep the first pair, and its right wing becomes the second pair's.
- Craft a pair with shears to remove the right wing. Do it again to get it back.
- Right-click an armour stand to put wings on it. Sneak and right-click with an empty hand to spread or fold them.
- Resource packs can change the trails, with the files in `assets/skyborne_wings/wing_trails/`.

## Requirements

- Minecraft 1.21.1 with NeoForge 21.1.150 or newer
- [GeckoLib](https://modrinth.com/mod/geckolib) 4.8 or newer
- [Curios API](https://modrinth.com/mod/curios) 9.5 or newer
- [Caelus API](https://modrinth.com/mod/caelus) 7.0 or newer

It works with Sodium and Iris. Shaders are tested with Complementary Reimagined and Euphoria Patches. Other packs may show the glow a bit differently.

You can change trails, glow, wingspan, camera tilt and the wing sound volumes in `config/skyborne_wings-client.toml`, and flight speed, flapping, hovering, stamina, overheating and durability in `config/skyborne_wings-server.toml`. Both are under the mod list's config button. The server's settings apply to everyone on it. If you change them while it's running, players need to rejoin to get the new values.

## Building

`./gradlew build` puts the jar in `build/libs`.

## Credits

Some sounds are built from CC0 samples: RPG Sounds and Sci-Fi Sounds by [Kenney](https://www.kenney.nl), "Dragon Flap" by Vishwa Jai, and "fast simple chop 5" by [dave.des](https://freesound.org/s/127197/).

## License

Code is MIT. Textures, models, sounds and the rest of the art are All Rights Reserved. See `LICENSE`.
