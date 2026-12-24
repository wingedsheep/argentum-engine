/**
 * The landing screen's "What's new" feed — hand-curated, newest first.
 *
 * Only milestones a player would notice belong here: a set becoming fully playable, a new way to
 * play, or a feature big enough to change how someone uses the site. A batch of cards, a bug fix or
 * a UI tweak does not. When in doubt, leave it out — the feed is only worth reading while it stays
 * short.
 *
 * A set entry is also a pitch: `body` says what the set is like to play (its world, its mechanics,
 * how its decks feel) and `tryIf` names the kind of player who will enjoy it, so someone can decide
 * from the feed alone whether it's worth a draft.
 *
 * `id` is what a viewer's read state is keyed on, so never change one after it ships; give a new
 * entry a new id instead. `date` is the day the work landed on `main` (`YYYY-MM-DD`).
 */

export type AnnouncementKind = 'set' | 'mode' | 'feature'

export interface Announcement {
  id: string
  date: string
  kind: AnnouncementKind
  title: string
  body: string
  /** Set code for `kind: 'set'`, rendered as the set's Keyrune symbol. */
  setCode?: string
  /** Who will enjoy it, completing "Try it if you like …". Every set entry has one. */
  tryIf?: string
}

export const ANNOUNCEMENTS: readonly Announcement[] = [
  {
    id: 'set-tmp',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'TMP',
    title: 'Tempest is complete',
    body:
      "Race across Rath with shadow creatures, or build a board of Slivers and watch which abilities you share with your opponent. Buyback can turn one Capsize into a late-game plan.",
    tryIf: 'evasive attacks, shared Sliver abilities and buyback',
  },
  {
    id: 'set-tsp',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'TSP',
    title: 'Time Spiral is complete',
    body:
      "Dominaria's past comes back in one draftable set: suspend a spell now and cast it for free later, turn discards into cheap madness spells, attack with flanking Knights or build a hive of Slivers. As in 2006, every pack holds one Timeshifted card from Magic's early years.",
    tryIf: 'old mechanics, combat tricks and planning a few turns ahead',
  },
  {
    id: 'set-v11',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'V11',
    title: 'From the Vault: Legends is complete',
    body:
      "All fifteen legendary creatures from this collector's box are ready for your decks. Copy your best creature with Kiki-Jiki, bring artifacts back with Sharuum, or cast creatures on anyone's turn with Teferi.",
    tryIf: 'building a deck around one legendary creature',
  },
  {
    id: 'set-c21',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C21',
    title: 'Commander 2021 is complete',
    body:
      "Five Strixhaven colleges, five decks. Chain instants with Prismari until one turn wins the game, or let Lorehold dig ancient artifacts back out of the graveyard.",
    tryIf: 'casting a string of spells for a big payoff',
  },
  {
    id: 'set-c20',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C20',
    title: 'Commander 2020 is complete',
    body:
      "Follow Ikoria's bonders. Cycle through your library for value, mutate one creature into a stack of threats, or send two partners out side by side.",
    tryIf: 'combining abilities on a single creature',
  },
  {
    id: 'set-c19',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C19',
    title: 'Commander 2019 is complete',
    body:
      "Four decks, each around one mechanic. Bluff with morphs, cast your best spells a second time from the graveyard, or discard cards to play them for their madness cost.",
    tryIf: 'hidden information and timing tricks',
  },
  {
    id: 'set-c18',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C18',
    title: 'Commander 2018 is complete',
    body:
      "Lead with a planeswalker instead of a creature. Estrid stacks Auras, Lord Windgrace throws lands away and brings them back, and Aminatou always knows what's on top.",
    tryIf: 'turning an unusual resource into a winning board',
  },
  {
    id: 'set-c17',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C17',
    title: 'Commander 2017 is complete',
    body:
      "Cats, Dragons, Vampires and Wizards each get a deck, and eminence lets their commanders help from the command zone before they are ever cast.",
    tryIf: 'building around a favorite creature type',
  },
  {
    id: 'set-c16',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C16',
    title: 'Commander 2016 is complete',
    body:
      "Pick two commanders with partner and combine their colors, or lead one of the first four-color legends. Undaunted spells get cheaper with every opponent at the table.",
    tryIf: 'finding unexpected commander pairings',
  },
  {
    id: 'set-c15',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C15',
    title: 'Commander 2015 is complete',
    body:
      "Earn experience counters that stay with you after your commander dies. Mizzix turns them into cheaper spells, while Meren digs bigger creatures out of the graveyard.",
    tryIf: 'growing stronger across repeated commander casts',
  },
  {
    id: 'set-c14',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C14',
    title: 'Commander 2014 is complete',
    body:
      "The first planeswalker commanders. Arm a growing army with Nahiri, trade scrap for better artifacts with Daretti, or cast lieutenants that shine beside your commander.",
    tryIf: 'mono-colored decks and planeswalker engines',
  },
  {
    id: 'set-c13',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'C13',
    title: 'Commander 2013 is complete',
    body:
      "Make the table offers it can't refuse: every opponent who takes a tempting offer makes yours bigger. Commanders like Prossh hit harder each time you recast them.",
    tryIf: 'negotiating over a tempting offer',
  },
  {
    id: 'set-cmd',
    date: '2026-12-24',
    kind: 'set',
    setCode: 'CMD',
    title: 'Commander 2011 is complete',
    body:
      "The set that started it all. Join forces so the whole table pays into one spell, then live with what everyone gets, led by three-color legends like Kaalia and The Mimeoplasm.",
    tryIf: 'shared payoffs and shifting alliances',
  },
  {
    id: 'set-wth',
    date: '2026-12-23',
    kind: 'set',
    setCode: 'WTH',
    title: 'Weatherlight is complete',
    body:
      "Finish the Mirage block with all 167 Weatherlight cards. Draft Rogue Elephant and Harvest Wurm together, or feed Barrow Ghoul with Buried Alive.",
    tryIf: 'graveyard tricks, phasing and risky early creatures',
  },
  {
    id: 'set-ice',
    date: '2026-12-23',
    kind: 'set',
    setCode: 'ICE',
    title: 'Ice Age is complete',
    body:
      "Draft fifteen-card packs with Incinerate, Brainstorm and Swords to Plowshares. Build a Kjeldoran band or race the rising cost of Illusionary Forces.",
    tryIf: 'combat tricks, cumulative upkeep and high-stakes combat',
  },
  {
    id: 'set-hml',
    date: '2026-12-23',
    kind: 'set',
    setCode: 'HML',
    title: 'Homelands is complete',
    body:
      "Draft eight-card packs from Ulgrotha. Raise a flock under Serra Aviary, call in Minotaurs with Didgeridoo, or wear down an attacker with Giant Oyster.",
    tryIf: 'tribal decks, repeatable damage and grinding creature combat',
  },
  {
    id: 'set-all',
    date: '2026-12-23',
    kind: 'set',
    setCode: 'ALL',
    title: 'Alliances is complete',
    body:
      "Open twelve-card packs from the thawing Ice Age. Race the rising upkeep on Yavimaya Ants, bring back Death Spark, or catch a spell with Force of Will while tapped out.",
    tryIf: 'free spells, graveyard tricks and high-stakes combat',
  },
  {
    id: 'set-mir',
    date: '2026-12-23',
    kind: 'set',
    setCode: 'MIR',
    title: 'Mirage is complete',
    body:
      "Draft the start of the Mirage block. Lead with flanking Knights, keep Tidal Wave ready for an ambush, and plan your attacks around creatures that phase in and out.",
    tryIf: 'old-school combat tricks and planning around phasing',
  },
  {
    id: 'set-vis',
    date: '2026-12-22',
    kind: 'set',
    setCode: 'VIS',
    title: 'Visions is complete',
    body:
      "Draft the second chapter of the Mirage block. Send flanking Knights into combat, wait for a flier to phase out, or combine your Chimeras into one enormous attacker.",
    tryIf: 'old-school combat tricks and planning around phasing',
  },
  {
    id: 'set-fut',
    date: '2026-12-16',
    kind: 'set',
    setCode: 'FUT',
    title: 'Future Sight is complete',
    body:
      "Future Sight is complete and draftable, with a keyword on nearly every card: shadow attackers slip past blockers, hellbent rewards an empty hand, delve and convoke make big spells cheap, its futureshifted cards preview mechanics from sets yet to come, and six new Slivers join the hive.",
    tryIf: 'a different keyword on every card and racing with shadow creatures',
  },
  {
    id: 'set-plc',
    date: '2026-12-15',
    kind: 'set',
    setCode: 'PLC',
    title: 'Planar Chaos is complete',
    body:
      "Dominaria through a warped mirror, now draftable: colour-shifted classics like Damnation and Sunlance turn up in new colours, vanishing creatures hit hard before they fade, suspend spells arrive turns later for free, and a Sliver for every enemy pair rewards a hive of your own.",
    tryIf: 'old cards in new colours and planning a few turns ahead',
  },
  {
    id: 'set-10e',
    date: '2026-12-11',
    kind: 'set',
    setCode: '10E',
    title: 'Tenth Edition is complete',
    body:
      "The last of the classic core sets, now draftable: a clean, creature-driven format where Pacifism, Terror and Incinerate keep boards honest, fliers race over stalled ground, and green ramps into Enormous Baloth. Each colour pair drafts its own deck, from white-blue Skyhunters to black-green Gravedigger value.",
    tryIf: 'classic core-set Limited with clean colour-pair decks',
  },
  {
    id: 'set-mor',
    date: '2026-12-11',
    kind: 'set',
    setCode: 'MOR',
    title: 'Morningtide is complete',
    body:
      "Lorwyn's tribes pick up their classes: kinship rewards a deck full of one creature type at every upkeep, prowl lets Rogues cast spells cheap after they connect, reinforce turns spare creatures in hand into +1/+1 counters, and the Bannerets make a tribe's spells cost less. Kithkin Soldiers, Faerie Rogues, Treefolk Shamans and Warriors each draft as their own deck.",
    tryIf: 'tribal decks and building around one creature type',
  },
  {
    id: 'set-shm',
    date: '2026-12-10',
    kind: 'set',
    setCode: 'SHM',
    title: 'Shadowmoor is complete',
    body:
      "Lorwyn's dark mirror: allied-colour hybrid cards fit either half of a pair, -1/-1 counters run the board as wither creatures maim blockers and persist creatures come back for a second life, and the untap symbol rewards creatures that sit tapped. Lieges, Cohorts and the Witch signposts reward a deck that commits to one allied pair.",
    tryIf: 'two-colour decks, sticky creatures and fighting over -1/-1 counters',
  },
  {
    id: 'set-eve',
    date: '2026-12-09',
    kind: 'set',
    setCode: 'EVE',
    title: 'Eventide is complete',
    body:
      "The other half of Shadowmoor's twilight: every gold card is an enemy-colour hybrid you can cast with either colour. Hatchlings shed their -1/-1 counters as you cast spells of their colours, Mimics grow when a spell is both of theirs, Hedge-Mages reward a deck split evenly between two basics, chroma counts the coloured pips you've stacked up, and retrace turns spare lands into spells.",
    tryIf: 'two-colour decks that commit hard, and cards that count your mana symbols',
  },
  {
    id: 'set-ala',
    date: '2026-12-09',
    kind: 'set',
    setCode: 'ALA',
    title: 'Shards of Alara is complete',
    body:
      "Five shards of a broken plane, each built on three allied colours: Bant swings with one exalted attacker, Esper fills the air with artifact creatures, Grixis brings its dead back with unearth, Jund feeds tokens to devour creatures, and Naya stomps in with creatures of power 5 or more. Pick a shard, grab the tri-lands and Panoramas to fix it, and fight over Ajani Vengeant, Sarkhan Vol and the Ultimatums.",
    tryIf: 'three-colour decks, gold cards and a clear plan for every shard',
  },
  {
    id: 'set-con',
    date: '2026-12-08',
    kind: 'set',
    setCode: 'CON',
    title: 'Conflux is complete',
    body:
      "The shards of Alara start to merge: domain cards grow with every basic land type you control, five-colour bombs like Progenitus and Maelstrom Archangel tempt you to splash everything, and the gold cards pull each shard toward its neighbours. Bant swings with one exalted attacker, Esper fills the air with artifacts, Grixis and Jund grind with removal and devour, and the best decks are the ones that fix their mana.",
    tryIf: 'splashing every colour, mana fixing and domain',
  },
  {
    id: 'set-arb',
    date: '2026-12-08',
    kind: 'set',
    setCode: 'ARB',
    title: 'Alara Reborn is complete',
    body:
      "The set where every card is gold: the five shards of Alara crash back together, and every pick is a pair or a whole shard. Cascade casts a second spell for free, Bant swings with one exalted attacker, Jund devours its own tokens, Grixis buries the board in removal and Naya smashes in with giants. Drafts and sealed pools are three-colour decks that trade two-for-ones all game.",
    tryIf: 'three-colour decks, gold cards and free spells from cascade',
  },
  {
    id: 'set-m10',
    date: '2026-12-07',
    kind: 'set',
    setCode: 'M10',
    title: 'Magic 2010 is complete',
    body:
      "The core set that rewrote the rules: Baneslayer Angel, Lightning Bolt, Doom Blade and Fireball sit beside five planeswalkers, Dragons and Demons, and lifelink and deathtouch matter in every combat. Drafts are clean colour-pair decks: fliers in white-blue, ramp into big green creatures, burn-backed aggro in black-red, so it plays cleanly and teaches well.",
    tryIf: 'classic core-set drafting with clean colour-pair decks',
  },
  {
    id: 'set-zen',
    date: '2026-12-07',
    kind: 'set',
    setCode: 'ZEN',
    title: 'Zendikar is complete',
    body:
      "Adventure on a world where the land itself fights back: landfall creatures that hit harder with every land drop, kicker spells that pay off later in the game, Allies that grow as the party gathers, quests that fill up with counters, and Traps you can spring for a fraction of their cost when an opponent oversteps. Games are fast and aggressive, decided by who hits their land drops.",
    tryIf: 'fast landfall aggro, kicker spells and cheap tricks that punish your opponent',
  },
  {
    id: 'set-wwk',
    date: '2026-12-06',
    kind: 'set',
    setCode: 'WWK',
    title: 'Worldwake is complete',
    body:
      "Zendikar's adventure continues: every land drop still matters, with landfall creatures, multikicker spells that scale with your mana, Allies that grow as the party gathers, and manlands like Celestial Colonnade and Raging Ravine that turn into creatures. Decks are fast and aggressive, racing on the back of a steady stream of lands.",
    tryIf: 'aggressive land-drop synergies and spells that scale with your mana',
  },
  {
    id: 'set-roe',
    date: '2026-12-05',
    kind: 'set',
    setCode: 'ROE',
    title: 'Rise of the Eldrazi is complete',
    body:
      "The Eldrazi titans wake on Zendikar: ramp with Eldrazi Spawn toward colourless giants whose annihilator eats the opponent's board, grow level-up creatures with spare mana, and keep your best creature alive with totem-armor umbras. Games are slow and defensive, decided by whoever lands the biggest monster first.",
    tryIf: 'ramping into enormous monsters and long, grindy games',
  },
  {
    id: 'set-m11',
    date: '2026-12-04',
    kind: 'set',
    setCode: 'M11',
    title: 'Magic 2011 is complete',
    body:
      "The 2011 core set mixes classics like Serra Angel, Lightning Bolt and Fireball with the five Titans, a cycle of Leylines, Mitotic Slime and Jace's Erasure for a mill plan. Drafts are straightforward colour-pair decks: fliers in white-blue, wurm ramp in red-green, mill or graveyard grinding in black, so it plays cleanly and teaches well.",
    tryIf: 'classic core-set drafting with clean colour-pair decks',
  },
  {
    id: 'set-som',
    date: '2026-12-04',
    kind: 'set',
    setCode: 'SOM',
    title: 'Scars of Mirrodin is complete',
    body:
      "Return to the metal plane as the Phyrexians creep in: Mirran decks count artifacts to switch on metalcraft, while infect creatures deal damage as -1/-1 counters and poison, and proliferate pushes every counter one step further. Drafts are a tug-of-war between artifact-heavy metalcraft aggro and poison decks that only need ten counters to win.",
    tryIf: 'artifact synergies, poison counters and racing an alternate win condition',
  },
  {
    id: 'set-mbs',
    date: '2026-12-03',
    kind: 'set',
    setCode: 'MBS',
    title: 'Mirrodin Besieged is complete',
    body:
      "Mirrodin is at war: the Mirran side swarms with battle cry attackers, metalcraft artifacts and living weapon Equipment that brings its own Germ, while the Phyrexians race to ten poison counters with infect and proliferate. Drafts are a faction choice between fast Mirran aggro and grinding Phyrexian poison decks, with artifacts holding both together.",
    tryIf: 'faction warfare, poison counters and artifact-heavy aggro',
  },
  {
    id: 'set-nph',
    date: '2026-12-03',
    kind: 'set',
    setCode: 'NPH',
    title: 'New Phyrexia is complete',
    body:
      "Phyrexia has won Mirrodin: Phyrexian mana lets you pay 2 life instead of coloured mana, so any deck can splash Dismember or Gut Shot, while infect creatures race to ten poison counters and Splicers flood the board with 3/3 Golems. Drafts swing between fast poison decks and grindy Golem and life-drain midrange, with your life total as one more resource to spend.",
    tryIf: 'poison counters, paying life for power and artifact-heavy boards',
  },
  {
    id: 'set-m12',
    date: '2026-12-01',
    kind: 'set',
    setCode: 'M12',
    title: 'Magic 2012 is complete',
    body:
      "The 2012 core set: bloodthirst creatures arrive bigger if you dealt damage first, cheap Phantasmal Illusions hit hard but die to any targeting, and the Titans and Mages anchor a classic toolbox of removal, fliers and burn. Drafts are straightforward two-colour decks where tempo, evasion and smart combat tricks decide the game.",
    tryIf: 'classic core-set Limited, aggressive starts and clean two-colour decks',
  },
  {
    id: 'set-isd',
    date: '2026-11-29',
    kind: 'set',
    setCode: 'ISD',
    title: 'Innistrad is complete',
    body:
      "The original gothic-horror plane: double-faced werewolves transform when a turn passes without spells, flashback turns your graveyard into a second hand, and morbid rewards you for every creature that died this turn. Drafts are tribal two-colour decks (Spirits fly, Zombies and self-mill skaabs recur, Vampires and Werewolves hit hard) where the humans hold the line.",
    tryIf: 'tribal synergies, graveyard value and transforming double-faced cards',
  },
  {
    id: 'set-dka',
    date: '2026-11-28',
    kind: 'set',
    setCode: 'DKA',
    title: 'Dark Ascension is complete',
    body:
      "Night falls harder on Innistrad: werewolves flip and stay flipped, undying horrors come back bigger, flashback lets spells strike twice, and fateful hour rewards the humans who fight on at 5 life or less. Drafts are tribal two-colour decks (Spirits, Zombies, Vampires, Werewolves and Humans) with a graveyard-fuelled midgame where nothing stays dead.",
    tryIf: 'tribal synergies, graveyard recursion and gothic horror',
  },
  {
    id: 'set-avr',
    date: '2026-11-27',
    kind: 'set',
    setCode: 'AVR',
    title: 'Avacyn Restored is complete',
    body:
      "Avacyn returns to Innistrad and the humans fight back: soulbond creatures pair up to share their bonuses, miracles turn a lucky draw into a game-swinging spell for almost nothing, and angels fill the skies while undying horrors refuse to stay dead. Drafts play as creature-heavy two-colour decks where who you pair with whom decides combat.",
    tryIf: 'creature-pairing synergies, big swingy topdecks and classic two-colour Limited',
  },
  {
    id: 'set-m13',
    date: '2026-11-26',
    kind: 'set',
    setCode: 'M13',
    title: 'Magic 2013 is complete',
    body:
      "Nicol Bolas's core set brings exalted back: knights, soldiers and Sublime Archangel reward attacking with one creature at a time, while fliers, Talrand's drake-making spells and big green bodies round out the colour pairs. Drafts play like classic core-set Limited, simple cards and clean two-colour decks where combat math decides the game.",
    tryIf: 'straightforward two-colour Limited and lone-attacker exalted aggression',
  },
  {
    id: 'set-rtr',
    date: '2026-11-26',
    kind: 'set',
    setCode: 'RTR',
    title: 'Return to Ravnica is complete',
    body:
      "The guild city returns with its first five guilds: Azorius detain locking down blockers, Izzet overload spells that hit every opposing creature, Rakdos unleash attackers, Golgari scavenge growing creatures from the graveyard and Selesnya populate copying tokens. Drafts settle into five distinct two-colour guild decks, with Guildgates and Keyrunes to stretch into a third colour.",
    tryIf: 'guild identity, two-colour decks and graveyard and token value',
  },
  {
    id: 'set-gtc',
    date: '2026-11-23',
    kind: 'set',
    setCode: 'GTC',
    title: 'Gatecrash is complete',
    body:
      "Five more Ravnican guilds storm the city: Boros battalion swarms, Dimir cipher spells that recast on every hit, Gruul bloodrush pump straight from hand, Orzhov extort draining a point per spell and Simic evolve creatures growing with each bigger arrival. Drafts settle into five sharply different two-colour decks, with Guildgates to stretch into a third colour.",
    tryIf: 'guild identity, aggressive two-colour decks and creatures that grow',
  },
  {
    id: 'set-m14',
    date: '2026-11-22',
    kind: 'set',
    setCode: 'M14',
    title: 'Magic 2014 is complete',
    body:
      'The 2013 core set: Slivers return as a hive where every new Sliver hands its keyword to the rest, beside evergreen staples — flyers, deathtouch, auras and burn. Drafts are straightforward, board-driven Magic where curve and combat tricks decide games, with a Sliver pile always tempting the brave.',
    tryIf: 'classic core-set Limited and creatures that make each other better',
  },
  {
    id: 'mode-primordial',
    date: '2026-11-22',
    kind: 'mode',
    title: 'Primordial',
    body:
      'A new constructed format built one set at a time: 40-card decks from a single block or standalone set — Zendikar block, Bloomburrow, Mirage block, Alpha — with exactly two rares or mythics, exactly six uncommons and as many commons as you like. Pick it in the deckbuilder and your first card settles the set: the catalogue narrows to it and the rarity budget fills in as you build. Also a lobby restriction and a Constructed format in matchmaking, where the AI brings a Primordial deck of its own.',
  },
  {
    id: 'set-dgm',
    date: '2026-11-22',
    kind: 'set',
    setCode: 'DGM',
    title: "Dragon's Maze is complete",
    body: "The Return to Ravnica finale sends all ten guilds racing through the Implicit Maze. Fuse split cards let you cast one half or both, each guild's champion leads its colour pair, and a land slot full of Guildgates (and the odd shockland or Maze's End) makes ten two-colour archetypes, from Azorius flyers to Rakdos unleash aggro, easy to splash.",
    tryIf: 'multicolour guild decks, flexible split cards and splashing a third colour',
  },
  {
    id: 'set-ths',
    date: '2026-11-21',
    kind: 'set',
    setCode: 'THS',
    title: 'Theros is complete',
    body: "The Greek-myth plane where gods walk among mortals. Heroic creatures grow every time you target them, bestow creatures double as Auras, monstrosity turns late-game mana into giants, and devotion wakes the gods, with ten two-colour archetypes from white-blue heroic fliers to black-red Minotaurs.",
    tryIf: 'heroic combat tricks, enchantment-rich decks and building towards a god',
  },
  {
    id: 'set-bng',
    date: '2026-11-20',
    kind: 'set',
    setCode: 'BNG',
    title: 'Born of the Gods is complete',
    body: "The second Theros set brings five new two-colour gods, from Ephara, God of the Polis to Xenagos, God of Revels. Tribute monsters make your opponent choose between a bigger creature and a painful bonus, inspired creatures pay off every time they untap after an attack, and heroic, bestow and devotion carry on, with Minotaurs charging in black-red.",
    tryIf: 'heroic combat tricks, punishing tribute choices and building towards a god',
  },
  {
    id: 'set-jou',
    date: '2026-11-19',
    kind: 'set',
    setCode: 'JOU',
    title: 'Journey into Nyx is complete',
    body: "The finale of the Theros block takes the war to the gods themselves. Strive spells grow by targeting more creatures, constellation rewards every enchantment you play, inspired creatures cash in each time they untap after an attack, while heroic, bestow and devotion carry on from Theros alongside the last five gods, Pharika and Keranos among them.",
    tryIf: 'enchantment-heavy decks, heroic combat tricks and building towards a god',
  },
  {
    id: 'set-m15',
    date: '2026-11-18',
    kind: 'set',
    setCode: 'M15',
    title: 'Magic 2015 is complete',
    body: "The summer 2014 core set brings back the Slivers, each sharing its ability with the whole hive, and convoke: tap your own creatures to help cast Triplicate Spirits, Siege Wurm or Stoke the Flames. Draft go-wide convoke tokens, artifact fliers, lifegain or a mono-colour deck pumped by its Paragon lord, with mythics like Garruk, Apex Predator and the Souls at the top end.",
    tryIf: 'straightforward core-set Limited, go-wide token decks and Slivers',
  },
  {
    id: 'set-frf',
    date: '2026-11-17',
    kind: 'set',
    setCode: 'FRF',
    title: 'Fate Reforged is complete',
    body: "Travel 1,280 years into Tarkir's past, when the five clans still fought the dragon broods. Manifest the top of your library into face-down 2/2s that may flip into something bigger, lean on your clan's tool (Abzan bolster, Jeskai prowess, Sultai delve, Mardu dash or Temur ferocious), choose Khans or Dragons as each Siege enters, and meet the Dragonlords before they took the throne.",
    tryIf: 'wedge-coloured clan decks, face-down mind games and Dragons',
  },
  {
    id: 'set-dtk',
    date: '2026-11-17',
    kind: 'set',
    setCode: 'DTK',
    title: 'Dragons of Tarkir is complete',
    body: "Tarkir's dragons survived, and five dragonlords now rule its clans. Draft one of five two-colour clans: Dromoka's bolster counters, Ojutai's spells and fliers, Silumgar's exploit sacrifices, Kolaghan's hasty dash attackers or Atarka's formidable stompers, with megamorph creatures hiding face down.",
    tryIf: 'two-colour clan decks, morph mind games and big Dragons',
  },
  {
    id: 'set-ori',
    date: '2026-11-14',
    kind: 'set',
    setCode: 'ORI',
    title: 'Magic Origins is complete',
    body: "Five legendary heroes flip into the first Gatewatch planeswalkers on the worlds where their sparks ignited. Renown creatures grow after they connect, spell mastery rewards a graveyard with two instants or sorceries, Thopter makers fill the skies, and prowess and menace keep attackers coming in a fast, creature-first core set.",
    tryIf: 'aggressive creature decks, origin-story planeswalkers and a classic core-set feel',
  },
  {
    id: 'set-bfz',
    date: '2026-11-14',
    kind: 'set',
    setCode: 'BFZ',
    title: 'Battle for Zendikar is complete',
    body: "Ulamog's devoid Eldrazi broods return to Zendikar. Ingest your opponent's library and process their exiled cards, ramp on Eldrazi Scions into colourless giants, awaken your lands into creatures and rally Allies to fight back, with landfall and converge rewarding every land and every colour you play.",
    tryIf: 'colourless Eldrazi, land-drop payoffs and building around a two-part engine',
  },
  {
    id: 'set-ogw',
    date: '2026-11-11',
    kind: 'set',
    setCode: 'OGW',
    title: 'Oath of the Gatewatch is complete',
    body: "The Gatewatch takes its oath on Zendikar against Kozilek's devoid Eldrazi. Draft Wastes to power colourless {C} costs, surge out two spells in one turn, spread support counters and tap Allies for cohort, across ten two-colour decks from surge spells and fliers tempo to colourless control and Eldrazi ramp.",
    tryIf: 'colourless Eldrazi, two-spell turns and building around an unusual mana base',
  },
  {
    id: 'set-soi',
    date: '2026-11-10',
    kind: 'set',
    setCode: 'SOI',
    title: 'Shadows over Innistrad is complete',
    body: "A gothic mystery on Innistrad. Investigate for Clues, fill your graveyard to switch on delirium, discard into madness and flip Werewolves on quiet turns, across ten two-colour decks from Spirit fliers and Zombie self-mill to Vampire madness, Human packs and Clue engines.",
    tryIf: 'graveyard puzzles, card-drawing grinds and tribal Innistrad horror',
  },
  {
    id: 'set-emn',
    date: '2026-11-09',
    kind: 'set',
    setCode: 'EMN',
    title: 'Eldritch Moon is complete',
    body: "Emrakul descends on Innistrad. Sacrifice creatures to emerge Eldrazi early, meld pairs into giants, escalate modal spells, and flip werewolves and Eldrazi-touched double-faced cards, across ten two-colour decks from Spirit fliers and Zombie self-mill to delirium and Vampire madness.",
    tryIf: 'graveyard value, sacrifice-to-cast tricks and tribal Innistrad horror',
  },
  {
    id: 'set-j25',
    date: '2026-11-08',
    kind: 'set',
    setCode: 'J25',
    title: 'Foundations Jumpstart is complete',
    body:
      'All 768 cards of the half-deck set released alongside Foundations are playable, and all 121 of its published packs are in Jump In: pick two of 46 themes — Vampires, Ninjas, Dinosaurs, Angels, Food and more — and play the 40-card deck they make. Choose Foundations under "Packs from" when you start a Jump In game.',
    tryIf: 'quick themed decks with no deckbuilding',
  },
  {
    id: 'feature-best-of-three',
    date: '2026-11-07',
    kind: 'feature',
    title: 'Best-of-three matches with sideboarding',
    body: 'Brackets can now play best-of-three matches. Between games you sideboard from the rest of your pool, the loser of the last game chooses whether to play or draw, and the match ends at two game wins. Between matches you can also rebuild your deck from your pool before readying up.',
  },
  {
    id: 'set-aer',
    date: '2026-11-07',
    kind: 'set',
    setCode: 'AER',
    title: 'Aether Revolt is complete',
    body: "Join the renegades rising against the Consulate on Kaladesh. Turn on revolt by sacrificing Servos and Implements, improvise big spells with your artifacts, and crew Vehicles, across ten two-colour decks from Thopter swarms to +1/+1 counters.",
    tryIf: 'artifact synergies, sacrifice value and aggressive Vehicle decks',
  },
  {
    id: 'set-kld',
    date: '2026-11-07',
    kind: 'set',
    setCode: 'KLD',
    title: 'Kaladesh is complete',
    body: "Join the Inventors' Fair on a plane of aether-powered artifice. Bank energy and spend it for bigger attacks, fabricate Servos or +1/+1 counters, and crew Vehicles with your smallest creatures, across ten two-colour decks from Thopter swarms to artifact aggro.",
    tryIf: 'artifact synergies and resource-juggling combat decks',
  },
  {
    id: 'set-akh',
    date: '2026-11-06',
    kind: 'set',
    setCode: 'AKH',
    title: 'Amonkhet is complete',
    body: "Prove your worth in the Trials of the five gods. Exert your creatures for bigger attacks, embalm the fallen back as Zombie tokens, cycle away what you don't need and cast aftermath spells a second time from the graveyard, across ten two-colour decks from Zombies to -1/-1 counters.",
    tryIf: 'aggressive combat decks and graveyard value',
  },
  {
    id: 'set-hou',
    date: '2026-11-05',
    kind: 'set',
    setCode: 'HOU',
    title: 'Hour of Devastation is complete',
    body: 'The God-Pharaoh returns to Amonkhet and the Hours bring ruin. Afflict punishes every block, aftermath spells get cast twice, exert and eternalize turn your creatures into relentless attackers, and Deserts reward the decks that play them, across ten two-colour decks from exert aggro to -1/-1 counters.',
    tryIf: 'aggressive creature decks and squeezing two spells out of one card',
  },
  {
    id: 'set-xln',
    date: '2026-11-05',
    kind: 'set',
    setCode: 'XLN',
    title: 'Ixalan is complete',
    body: 'Sail for the hidden golden city as Pirates, Dinosaurs, Merfolk and Vampires race to claim it. Explore grows your creatures while it digs for lands, raid pays off attacking every turn, enrage Dinosaurs punish every block, and Treasure fuels the Pirates\' biggest plays across ten two-colour decks.',
    tryIf: 'tribal decks and attacking every turn',
  },
  {
    id: 'set-rix',
    date: '2026-11-04',
    kind: 'set',
    setCode: 'RIX',
    title: 'Rivals of Ixalan is complete',
    body: 'Race Pirates, Dinosaurs, Merfolk and Vampires to the golden city of Orazca. Ascend rewards a wide board with the city\'s blessing, enrage Dinosaurs punish every block, and its four tribes spread across the ten two-colour decks.',
    tryIf: 'tribal decks and building a wide board',
  },
  {
    id: 'set-trk',
    date: '2026-11-03',
    kind: 'set',
    setCode: 'TRK',
    title: 'Star Trek is complete',
    body:
      "Star Trek puts the Federation, Klingons, Borg and more on the battlefield: crew and station Spacecraft, face dilemmas with modal spells, assimilate cards into a Borg collective and explore strange new worlds with Planet tokens. Each colour pair has a plan, from hasty Klingon Warriors in black-red to +1/+1 counter medics in green-white, and every pack's land slot can open a Planet dual.",
    tryIf: 'modal-spell value, Spacecraft and go-wide artifact armies',
  },
  {
    id: 'set-m19',
    date: '2026-11-03',
    kind: 'set',
    setCode: 'M19',
    title: 'Core Set 2019 is complete',
    body:
      "Core Set 2019 follows Nicol Bolas's return with Dragons, elder-dragon bombs and five planeswalkers, built from clean, classic Magic rather than set mechanics. Each colour pair has its own plan: artifacts in white-blue, spells-matter Enigma Drakes in blue-red, lifegain Vampires in white-black, sacrifice aggro in black-red and Dragon ramp in red-green, with a dual land in a third of packs.",
    tryIf: 'straightforward, back-to-basics Limited with Dragons and planeswalkers',
  },
  {
    id: 'set-grn',
    date: '2026-11-02',
    kind: 'set',
    setCode: 'GRN',
    title: 'Guilds of Ravnica is complete',
    body:
      'Guilds of Ravnica opens the return to the city-plane with five guilds: Boros mentor grows smaller attackers, Dimir surveil sculpts your draws, Golgari undergrowth feeds off creatures in your graveyard, Izzet jump-start casts spells twice, and Selesnya convoke taps a wide board to cast big spells early. Every pack opens a Guildgate, so splashing a third colour is easy.',
    tryIf: 'guild-based two-colour Limited, graveyard value and spells-matter tempo',
  },
  {
    id: 'set-rna',
    date: '2026-11-02',
    kind: 'set',
    setCode: 'RNA',
    title: 'Ravnica Allegiance is complete',
    body:
      'Ravnica Allegiance brings back five guilds, each with its own mechanic: Azorius addendum rewards main-phase instants, Orzhov afterlife leaves flying Spirits behind, Rakdos spectacle discounts spells once the opponent is bleeding, Gruul riot hands out haste or counters, and Simic adapt grows its creatures. Every pack opens a Guildgate, so dipping into a third colour is easy.',
    tryIf: 'guild-based two-colour Limited and aggressive or counters-driven decks',
  },
  {
    id: 'set-war',
    date: '2026-11-01',
    kind: 'set',
    setCode: 'WAR',
    title: 'War of the Spark is complete',
    body:
      "War of the Spark is the Ravnica finale: Bolas's Dreadhorde invades, and every pack holds a planeswalker, from uncommon walkers with a static ability to the mythic bombs. Amass builds a growing Zombie Army, proliferate pumps counters and loyalty alike, and every colour pair has a plan, from wide teams of soldiers to an ever-growing undead army.",
    tryIf: 'planeswalker-heavy Limited, counters and proliferate',
  },
  {
    id: 'set-m20',
    date: '2026-10-31',
    kind: 'set',
    setCode: 'M20',
    title: 'Core Set 2020 is complete',
    body:
      "Core Set 2020 is a classic core set with a tribal twist: Elementals swarm in blue, red and green, ramping lands onto the battlefield with Risen Reef or trampling in behind Creeping Trailblazer. Every colour pair has a straightforward plan, from white-blue fliers and black-white life drain to black-green value from creatures dying, while the Cavaliers and Chandra headline the bombs.",
    tryIf: 'clean, classic Limited and Elemental tribal decks',
  },
  {
    id: 'set-eld',
    date: '2026-10-31',
    kind: 'set',
    setCode: 'ELD',
    title: 'Throne of Eldraine is complete',
    body:
      "Throne of Eldraine is a fairy-tale world of five castles and the enchanted wilds beyond: Adventure cards let you cast a spell first and the creature later, so one card does two jobs. Knights race for the throne in red, white and black, Food decks bake their way to a long game, blue-black mills both libraries for Drown in the Loch, and adamant rewards going nearly mono-coloured.",
    tryIf: 'two-for-one Adventure cards, Knight aggro and Food value',
  },
  {
    id: 'set-iko',
    date: '2026-10-31',
    kind: 'set',
    setCode: 'IKO',
    title: 'Ikoria: Lair of Behemoths is complete',
    body:
      "Ikoria is a world of colossal monsters: mutate one creature onto another to build a single towering threat that collects every ability underneath, while Humans bond with beasts by handing out flying, menace, trample and vigilance counters. Cycling keeps every hand smooth and feeds payoffs like Zenith Flare, and each two-colour pair has its own plan, from Sprite Dragon spells to Boneyard Lurker graveyard mutate.",
    tryIf: 'building one huge monster, keyword counters and cycling',
  },
  {
    id: 'set-thb',
    date: '2026-10-31',
    kind: 'set',
    setCode: 'THB',
    title: 'Theros Beyond Death is complete',
    body:
      "Descend into the Underworld of Theros, where the gods reward devotion: stack your colour's mana symbols to wake Heliod, Thassa or Purphoros, chain enchantments for constellation triggers, and give your heroes Auras that pay off every time they're targeted. Escape lets graveyard cards come back by exiling others, so long games turn on Uro, Kroxa and recurring Underworld creatures, while Sagas play out their story over several turns.",
    tryIf: 'enchantments, Aura-boosted heroes and graveyard recursion',
  },
  {
    id: 'feature-set-guide',
    date: '2026-10-30',
    kind: 'feature',
    title: 'The Set guide: find a set to play',
    body:
      'Set guide, in the top bar, is a guide to every set you can draft or play sealed: what each is about, how its games play, and power, speed and complexity ratings. Filter for easy-to-learn or fast formats, see every set on one speed-by-complexity map, or put up to four side by side. The lobby’s set picker shows the same summary for whichever set you point at, and the play screen shows it under the set you chose.',
  },
  {
    id: 'set-m21',
    date: '2026-10-30',
    kind: 'set',
    setCode: 'M21',
    title: 'Core Set 2021 is complete',
    body:
      "Teferi, Basri, Chandra, Liliana and Garruk headline a straightforward core set where every two-colour pair has a clear plan: Watcher of the Spheres fliers, Conclave Mentor counters, Indulging Patrician life drain, Dire Fleet Warmonger sacrifice aggro and Leafkin Avenger's big creatures. Removal is plentiful and the bombs are huge, so games swing on who draws Terror of the Peaks first.",
    tryIf: 'classic two-colour Limited, big dragons and planeswalkers',
  },
  {
    id: 'mode-highlander',
    date: '2026-10-29',
    kind: 'mode',
    title: 'Highlander and Canadian Highlander',
    body:
      'Two new constructed formats: 100-card singleton decks over the Vintage card pool, no commander, 20 life. Canadian Highlander adds its points list, so you can play Black Lotus or Sol Ring as long as the deck stays within 10 points. Pick either in the deckbuilder, as a lobby’s deck restriction, or as a Constructed format in matchmaking.',
  },
  {
    id: 'set-znr',
    date: '2026-10-28',
    kind: 'set',
    setCode: 'ZNR',
    title: 'Zendikar Rising is complete',
    body:
      "Return to Zendikar's adventure world: gather a party of Clerics, Rogues, Warriors and Wizards to power party payoffs, kick spells for bigger effects, and trigger landfall with every land drop. Every pack opens a modal double-faced card that is a spell or a land as you need it, so decks rarely flood or screw while they race, mill or ramp.",
    tryIf: 'landfall, kicker and building a party of adventurers',
  },
  {
    id: 'set-khm',
    date: '2026-10-27',
    kind: 'set',
    setCode: 'KHM',
    title: 'Kaldheim is complete',
    body:
      'Raid the Norse-inspired realms of Kaldheim: foretell spells into exile to cast them cheaply later, boast with creatures that attacked, and play snow lands to power snow payoffs. Double-faced Gods pair a creature with a spell or artifact, Sagas unfold chapter by chapter, and tribes of Elves, Giants, Berserkers and Zombies give each colour pair its own clan.',
    tryIf: 'tribal clans, snow mana and planning turns ahead with foretell',
  },
  {
    id: 'set-afr',
    date: '2026-10-25',
    kind: 'set',
    setCode: 'AFR',
    title: 'Adventures in the Forgotten Realms is complete',
    body:
      "Grab your party and head into Dungeons & Dragons: venture into dungeons room by room, roll a d20 for spells with tiered results, and gain levels in Classes that grow stronger as the game goes on. Pack tactics rewards big attacks, Treasure fuels splashy spells, and Equipment and life gain decks give every colour pair its own adventure.",
    tryIf: 'dice rolling, dungeon crawling and Dungeons & Dragons flavour',
  },
  {
    id: 'set-stx',
    date: '2026-10-25',
    kind: 'set',
    setCode: 'STX',
    title: 'Strixhaven: School of Mages is complete',
    body:
      "Enrol at Strixhaven, where five colleges each pair two colours: Silverquill's inkling wordsmiths, Prismari's elemental artists, Witherbloom's Pest-draining alchemists, Lorehold's spirited historians and Quandrix's fractal mathematicians. Magecraft rewards every instant and sorcery you cast or copy, learn fetches Lessons from outside the game, and ward, Masteries and the five Elder Dragon founders round out a set built for spell-heavy decks.",
    tryIf: 'instants and sorceries, two-colour college decks and value from every spell you cast',
  },
  {
    id: 'set-mid',
    date: '2026-10-23',
    kind: 'set',
    setCode: 'MID',
    title: 'Innistrad: Midnight Hunt is complete',
    body:
      "Survive the longest night on Innistrad: day and night flip Werewolves between human and beast, flashback and disturb bring spells and Spirits back from the graveyard, and coven rewards Humans for banding together against decayed Zombie hordes and Vampires out for blood. Every pack opens two double-faced cards, and decks reward planning around the graveyard and the time of day.",
    tryIf: 'graveyard value, flashback spells and Werewolves that transform with the time of day',
  },
  {
    id: 'set-mat',
    date: '2026-10-21',
    kind: 'set',
    setCode: 'MAT',
    title: 'March of the Machine: The Aftermath is complete',
    body:
      "The epilogue to the Phyrexian invasion: 50 cards built around legends of the multiverse picking up the pieces, most of them multicolour, from Nahiri and Sarkhan to a five-colour Niv-Mizzet. Its 5-card Epilogue Boosters mix into March of the Machine or any other set, adding a rare-heavy layer of legends, recursion and death-and-counters payoffs to a draft.",
    tryIf: 'multicolour legends and a rare-rich bonus pack mixed into another set',
  },
  {
    id: 'set-leg',
    date: '2026-10-21',
    kind: 'set',
    setCode: 'LEG',
    title: 'Legends is complete',
    body:
      "Magic's first big expansion of all-new cards brought the original legendary creatures: gold heroes and villains like Nicol Bolas and the Elder Dragons, alongside rampaging beasts, banding armies and world enchantments that rewrite the rules for every player. Decks lean on two or three colours and one game-changing legend at the top of the curve.",
    tryIf: 'old-school Magic, multicolour legends and rules-bending enchantments',
  },
  {
    id: 'set-neo',
    date: '2026-10-20',
    kind: 'set',
    setCode: 'NEO',
    title: 'Kamigawa: Neon Dynasty is complete',
    body:
      'Return to a Kamigawa of neon cities and ancient kami: Ninjas slip in with ninjutsu, Samurai and Warriors strike alone, pilots crew mechs, and modified creatures grow with counters, Equipment and Auras. Flipping Sagas, channel lands and artifacts-meet-enchantments decks round out a draft full of tempo and tricks.',
    tryIf: 'tempo tricks, Vehicles and Equipment, and decks that mix artifacts with enchantments',
  },
  {
    id: 'feature-order-your-triggers',
    date: '2026-10-19',
    kind: 'feature',
    title: 'Order your own triggers',
    body:
      'When several of your abilities trigger at once you can now choose the order they go on the stack — scry before the draw, make the token before the anthem trigger counts. Turn off Order my triggers automatically in Preferences → Gameplay, and the game asks whenever the order can matter, with a list you drag into place.',
  },
  {
    id: 'set-snc',
    date: '2026-10-17',
    kind: 'set',
    setCode: 'SNC',
    title: 'Streets of New Capenna is complete',
    body:
      'Pick a crime family and run the streets of an art-deco city of demons and angels: the Brokers guard their creatures with shield counters, the Obscura connive, the Maestros cast spells with casualty, the Riveteers blitz in hasty bruisers, and the Cabaretti throw Citizen parties. Three-colour decks are the norm, held together by tri-lands and Treasure.',
    tryIf: 'three-colour decks, sacrifice-for-value and go-wide token swarms',
  },
  {
    id: 'feature-playing-for-ante',
    date: '2026-10-17',
    kind: 'feature',
    title: 'Play for ante',
    body:
      'Raise the stakes the old-fashioned way. Turn on Play for ante in a lobby and each player antes a random card from their deck before the opening draw — the winner takes the pile. In a sealed or draft tournament the cards you win join your pool for the rest of the event; anywhere else they go up as trophies in the new Spoils panel on your profile. It also unlocks the ante cards: Contract from Below, Darkpact, Demonic Attorney, Jeweled Bird and Bronze Tablet. Ranked games never play for ante.',
  },
  {
    id: 'set-pip',
    date: '2026-10-17',
    kind: 'set',
    setCode: 'PIP',
    title: 'Fallout is complete',
    body:
      'All four Fallout Commander decks are playable in the Wasteland: rad counters mill players and drain their life, Junk tokens dig for one more card, energy fuels Science! decks, and Vault locations and V.A.T.S. spells reward you for the long game. Dogmeat suits up Auras and Equipment, Caesar marches out a legion of tokens, and the Wise Mothman feeds mutants off the rads.',
    tryIf: 'Commander precons, rad-counter mill and Aura-and-Equipment voltron',
  },
  {
    id: 'feature-card-browser',
    date: '2026-10-14',
    kind: 'feature',
    title: 'Browse every card',
    body:
      'Cards, in the top bar, is a card browser with nothing to build: every card you can play, with the deckbuilder’s search and filters and bigger tiles. Click a card to see it up close — its Oracle text, every printing’s art, the formats it is legal in — and step through the results with the arrow keys. Click its type or set to search for more like it, or start a deck (or a Commander deck) around it in one click.',
  },
  {
    id: 'set-dmu',
    date: '2026-10-13',
    kind: 'set',
    setCode: 'DMU',
    title: 'Dominaria United is complete',
    body:
      'Dominaria’s coalition makes its stand against the Phyrexian invasion, and every card is playable: domain rewards you for gathering basic land types, kicker lets spells scale up late, enlist taps a creature to power up an attacker, and read ahead lets you start a Saga on any chapter. Every draft pack opens a legendary creature, and the ten two-colour signposts range from Soldier swarms to spell-slinging Wizards and five-colour domain ramp.',
    tryIf: 'legendary creatures, multicolour domain decks and flexible kicker spells',
  },
  {
    id: 'set-bro',
    date: '2026-10-13',
    kind: 'set',
    setCode: 'BRO',
    title: 'The Brothers’ War is complete',
    body:
      'Urza and Mishra’s war over Dominaria is fully playable: artifact creatures you can prototype cheap early or cast full-size late, unearth to drag Mishra’s war machines back for one last attack, Powerstones that only fuel artifacts, and two meld pairs that fuse into Urza, Planeswalker and Mishra, Lost to Phyrexia. Decks lean hard on artifacts and reward building a war machine turn by turn.',
    tryIf: 'artifact synergies, flexible-cost threats and graveyard recursion',
  },
  {
    id: 'feature-dungeons-initiative',
    date: '2026-10-12',
    kind: 'feature',
    title: 'Dungeons and the initiative',
    body:
      'Venture into the dungeon: pick Lost Mine of Phandelver, Dungeon of the Mad Mage or Tomb of Annihilation, then choose your path room by room on the dungeon map. The initiative is here too — take it and you venture into Undercity every upkeep, until someone hits you in combat and steals it. Each player’s dungeon shows in their command zone, and 🗝️ marks who has the initiative. White Plume Adventurer, Seasoned Dungeoneer, Nadaar and friends are ready for your Commander decks.',
  },
  {
    id: 'feature-companions',
    date: '2026-10-12',
    kind: 'feature',
    title: 'Companions',
    body:
      'Companions work in every format, Commander included. Put a card with Companion — Zirda, Kaheera, Keruga — on your sideboard and mark it as your companion; the deckbuilder checks its condition against your deck. In the game it waits face up beside your command zone, and once per game, at sorcery speed, you can pay {3} to put it into your hand. Imported lists with a Companion section set it for you.',
  },
  {
    id: 'feature-partner-commanders',
    date: '2026-10-12',
    kind: 'feature',
    title: 'Partner commanders',
    body:
      'Commander decks can now have two commanders: Partner, Partner—Friends forever and the other “Partner—” pairs, “Partner with”, Choose a Background and Doctor’s companion. Crown both in the deckbuilder, and imported lists with two commanders keep both. The deck is 100 cards including the pair, its colour identity is theirs combined, and each commander has its own tax and its own commander damage.',
  },
  {
    id: 'set-blc',
    date: '2026-10-12',
    kind: 'set',
    setCode: 'BLC',
    title: 'Bloomburrow Commander is complete',
    body:
      'All four Bloomburrow Commander decks are playable: Bello animates an army of artifacts and enchantments, Zinnia gives your creature spells offspring, Ms. Bumbleflower hands out gifts to the whole table, and Hazel’s Squirrels go wide on Food and forage. Big multiplayer turns with a cozy woodland cast.',
    tryIf: 'Commander precons, token swarms and table-wide politics',
  },
  {
    id: 'feature-cubes-page',
    date: '2026-10-11',
    kind: 'feature',
    title: 'Cubes, set cubes and share links',
    body:
      'The deckbuilder now builds cubes too — flip Decks | Cubes at the top and browse cards just as you would for a deck. Start a cube from a whole set — each card at its printed rarity — extend it with any other cards, and draft it as real Play or Draft Boosters with mythics one pack in eight: all of Bloomburrow plus Bloomburrow Commander’s new cards is a few clicks. Share a cube by link so friends can view it, keep a copy, or open a lobby with it in one click.',
  },
  {
    id: 'feature-avatars',
    date: '2026-10-09',
    kind: 'feature',
    title: 'Avatars',
    body:
      'Give your account a face: choose from 56 painted portraits, or frame any part of any card’s art — any printing — as your own. Click your avatar on your profile to choose; it shows in the account menu, to friends and in messages, and in your life orb at the table.',
  },
  {
    id: 'feature-preferences',
    date: '2026-10-09',
    kind: 'feature',
    title: 'Preferences',
    body:
      'Set the table up your way from the gear on the home screen, or mid-game beside the fullscreen button: the priority mode games start in, standing stops for both turns, when identical lands, creatures and other permanents stack and how big a stack gets, auto-tap, reduced motion and the hover preview. Signed in, they follow you to every device.',
  },
  {
    id: 'feature-messages',
    date: '2026-10-09',
    kind: 'feature',
    title: 'Messages',
    body:
      'Message other players from Messages in the account menu, or from a friend’s row or any player’s profile. Friends can talk freely; a message from someone you haven’t friended arrives as a request you can accept, delete or block.',
  },
  {
    id: 'mode-matchmaking',
    date: '2026-10-08',
    kind: 'mode',
    title: 'Matchmaking',
    body:
      'Find an opponent without an invite. Pick a mode on the home screen — Random deck, Jump In, Momir Basic or a Constructed format — then search; ranked pairs you with someone close to your rating. Queues with players already waiting are shown, so you can join one and start at once.',
  },
  {
    id: 'set-leb',
    date: '2026-10-08',
    kind: 'set',
    setCode: 'LEB',
    title: 'Limited Edition Beta is complete',
    body:
      'The second printing of Magic’s first set, two months after Alpha: the same Power Nine and dual lands, plus the two cards Alpha left out, Circle of Protection: Black and Volcanic Island.',
    tryIf: 'Magic history and the most iconic cards ever printed',
  },
  {
    id: 'set-lea',
    date: '2026-10-07',
    kind: 'set',
    setCode: 'LEA',
    title: 'Limited Edition Alpha is complete',
    body:
      'Where Magic began, in 1993: Black Lotus, the original dual lands, Shivan Dragon, Lord of the Pit and Wrath of God. Five colours of raw, unbalanced power from before anyone knew what a fair card looked like.',
    tryIf: 'Magic history and the most iconic cards ever printed',
  },
  {
    id: 'set-j22',
    date: '2026-10-07',
    kind: 'set',
    setCode: 'J22',
    title: 'Jumpstart 2022 is complete',
    body:
      'Mix and match themes from across Magic: Goblins, snow creatures, blink tricks, giant monsters and more. Combine two themed packs for a ready-to-play deck, or explore the full set in Limited.',
    tryIf: 'surprising theme combinations and quick games without deckbuilding',
  },
  {
    id: 'mode-jump-in',
    date: '2026-10-07',
    kind: 'mode',
    title: 'Jump In / Jumpstart',
    body: 'Choose two themed 20-card packs and play their combined deck, lands included. No deckbuilding needed. Play with friends or AI, starting with Jumpstart 2022 or the original Jumpstart set. Find Jump In under Play → What are you playing with?',
  },
  {
    id: 'set-om1',
    date: '2026-10-05',
    kind: 'set',
    setCode: 'OM1',
    title: 'Through the Omenpaths is complete',
    body:
      'Marvel’s Spider-Man retold on Magic’s own planes: the same cards and draft as Spider-Man, with new names and art for every hero and villain. Pick its printings in the deckbuilder or draft it as its own set.',
    tryIf: 'the Spider-Man draft without leaving the Multiverse',
  },
  {
    id: 'set-mh3',
    date: '2026-10-04',
    kind: 'set',
    setCode: 'MH3',
    title: 'Modern Horizons 3 is complete',
    body:
      'A high-powered set built for Modern: the Eldrazi return, energy is back, and five legendary creatures flip into planeswalkers. Draft is fast, swingy and full of bombs.',
    tryIf: 'big power, splashy rares and deep synergies',
  },
  {
    id: 'feature-replay-files',
    date: '2026-10-02',
    kind: 'feature',
    title: 'Replay files',
    body: 'Export any game as a compact replay file, and upload one to watch it back.',
  },
  {
    id: 'set-one',
    date: '2026-10-02',
    kind: 'set',
    setCode: 'ONE',
    title: 'Phyrexia: All Will Be One is complete',
    body:
      'The Phyrexians’ metal home plane. Toxic creatures poison opponents toward ten counters, oil counters fuel Phyrexian machines, and corrupted cards turn deadly once a foe has three poison.',
    tryIf: 'an alternate way to win and aggressive poison decks',
  },
  {
    id: 'set-s99',
    date: '2026-09-30',
    kind: 'set',
    setCode: 'S99',
    title: 'Starter 1999 is complete',
    body:
      'A 1999 set made to teach the game: honest creatures, simple removal and card draw, and no complicated rules.',
    tryIf: 'learning the basics, or a relaxed old-school game',
  },
  {
    id: 'set-ptk',
    date: '2026-09-29',
    kind: 'set',
    setCode: 'PTK',
    title: 'Portal Three Kingdoms is complete',
    body:
      'Portal’s retelling of China’s Three Kingdoms era. Beginner-friendly cards with almost no instants, and horsemanship: evasion only other horsemen can block.',
    tryIf: 'plain creature combat at an old-school pace',
  },
  {
    id: 'set-mom',
    date: '2026-09-29',
    kind: 'set',
    setCode: 'MOM',
    title: 'March of the Machine is complete',
    body:
      'The Phyrexian invasion of the Multiverse. Battles are a new card type you attack to flip, incubate builds Phyrexian armies, and backup passes abilities across your team.',
    tryIf: 'big multiverse battles and transforming cards',
  },
  {
    id: 'set-p02',
    date: '2026-09-28',
    kind: 'set',
    setCode: 'P02',
    title: 'Portal Second Age is complete',
    body:
      'The 1998 follow-up to Portal: beginner-friendly cards, sorcery-speed tricks and straightforward creature battles.',
    tryIf: 'simple, readable games at a slower pace',
  },
  {
    id: 'set-chk',
    date: '2026-09-27',
    kind: 'set',
    setCode: 'CHK',
    title: 'Champions of Kamigawa is complete',
    body:
      'Mortals at war with the kami of a feudal-Japan-inspired world. Spirits and Arcane spells feed splice and soulshift, Samurai fight with bushido, and legendary heroes flip into stronger forms.',
    tryIf: 'Spirits, legends and Japanese-inspired flavour',
  },
  {
    id: 'set-fra',
    date: '2026-09-24',
    kind: 'set',
    setCode: 'FRA',
    title: 'Reality Fracture is complete',
    body:
      'Planeswalkers at an academy. Scry and surveil to empower your own Jace token, swarm with 2/2 Cadets, and prepare permanents that let you cast a copy of their spell later. Ten two-colour archetypes, from surveil tempo to graveyard control.',
    tryIf: 'card selection, planeswalkers and lots of archetypes to explore',
  },
  {
    id: 'set-lrw',
    date: '2026-09-24',
    kind: 'set',
    setCode: 'LRW',
    title: 'Lorwyn is complete',
    body:
      'A sunlit fairy-tale world where every tribe has its own deck: Kithkin, Merfolk, Faeries, Elves, Goblins, Giants, Elementals and Treefolk. Clash, champion and evoke reward knowing your creature types.',
    tryIf: 'tribal synergies and creature-type deckbuilding',
  },
  {
    id: 'set-rav',
    date: '2026-09-24',
    kind: 'set',
    setCode: 'RAV',
    title: 'Ravnica: City of Guilds is complete',
    body:
      'The city-plane of guilds, where each two-colour guild plays its own way: Boros radiance, Selesnya convoke, Golgari dredge and Dimir transmute. A deep, beloved draft format.',
    tryIf: 'multicolour decks and strong guild identities',
  },
  {
    id: 'set-vow',
    date: '2026-09-01',
    kind: 'set',
    setCode: 'VOW',
    title: 'Innistrad: Crimson Vow is complete',
    body:
      'A vampire wedding on gothic-horror Innistrad. Werewolves flip at nightfall, Blood tokens fuel looting, and training and exploit reward smart attacks and sacrifices.',
    tryIf: 'day/night swings, spooky flavour and grindy combat',
  },
  {
    id: 'feature-learn-to-play',
    date: '2026-08-28',
    kind: 'feature',
    title: 'Learn to Play',
    body: 'Five coached games against the AI that teach Magic and the table from scratch.',
  },
  {
    id: 'set-arn',
    date: '2026-08-24',
    kind: 'set',
    setCode: 'ARN',
    title: 'Arabian Nights is complete',
    body:
      'Magic’s first expansion, from 1993, drawn from the Thousand and One Nights: djinn, efreet, flying carpets and the original City of Brass.',
    tryIf: 'Magic history and classic old-school cards',
  },
  {
    id: 'set-ddq',
    date: '2026-08-24',
    kind: 'set',
    setCode: 'DDQ',
    title: 'Duel Decks: Blessed vs. Cursed is complete',
    body:
      'Two ready-made Innistrad decks built to face each other: Humans and holy Spirits against Zombies and the curses of the night.',
    tryIf: 'an evenly matched duel with no deckbuilding',
  },
  {
    id: 'set-fem',
    date: '2026-08-23',
    kind: 'set',
    setCode: 'FEM',
    title: 'Fallen Empires is complete',
    body:
      'A 1994 tale of dwindling empires: Thallids grow spore counters into Saprolings, Thrulls are sacrificed for value, and Homarids and Orcs fight over the scraps. Low power, high charm.',
    tryIf: 'Magic history and tokens done the old way',
  },
  {
    id: 'set-drk',
    date: '2026-08-23',
    kind: 'set',
    setCode: 'DRK',
    title: 'The Dark is complete',
    body:
      'Magic’s darkest early expansion: a low-power, flavour-first set of cults, curses and strange artifacts from 1994.',
    tryIf: 'Magic history and odd, characterful cards',
  },
  {
    id: 'set-mkm',
    date: '2026-08-21',
    kind: 'set',
    setCode: 'MKM',
    title: 'Murders at Karlov Manor is complete',
    body:
      'A murder mystery on Ravnica. Detectives collect evidence from the graveyard, suspects get menace and can’t block, and disguised creatures hide face down until revealed.',
    tryIf: 'detective flavour, face-down bluffing and graveyard play',
  },
  {
    id: 'set-mrd',
    date: '2026-08-21',
    kind: 'set',
    setCode: 'MRD',
    title: 'Mirrodin is complete',
    body:
      'A plane made of metal, where artifacts are everything: affinity makes spells nearly free, Equipment suits up your team, and Myr ramp you into robots.',
    tryIf: 'artifacts and fast, explosive starts',
  },
  {
    id: 'set-msh',
    date: '2026-08-17',
    kind: 'set',
    setCode: 'MSH',
    title: 'Marvel Super Heroes is complete',
    body:
      'Marvel’s heroes and villains assemble. Power-up gives each hero a one-time boost that’s cheaper the turn it arrives, and teamwork lets you tap your creatures to supercharge a spell.',
    tryIf: 'comic-book flavour and building a team',
  },
  {
    id: 'set-hob',
    date: '2026-08-15',
    kind: 'set',
    setCode: 'HOB',
    title: 'The Hobbit is complete',
    body:
      'Bilbo’s journey to the Lonely Mountain: amass Goblin armies, recruit your company, and hoard Treasure on the way to the dragon.',
    tryIf: 'Tolkien, armies of tokens and treasure-fuelled ramp',
  },
  {
    id: 'set-inr',
    date: '2026-08-08',
    kind: 'set',
    setCode: 'INR',
    title: 'Innistrad Remastered is complete',
    body:
      'A greatest-hits tour of gothic Innistrad: Spirits, Zombies, Vampires and Werewolves, with madness, morbid and self-mill all in one draft.',
    tryIf: 'horror flavour and a graveyard-heavy draft',
  },
  {
    id: 'set-spm',
    date: '2026-08-04',
    kind: 'set',
    setCode: 'SPM',
    title: 'Marvel’s Spider-Man is complete',
    body:
      'Marvel’s Spider-Man: heroes and villains of New York trade blows, with web-slinging and plenty of rogues’-gallery legends.',
    tryIf: 'comic-book flavour and legendary characters',
  },
  {
    id: 'set-dft',
    date: '2026-08-03',
    kind: 'set',
    setCode: 'DFT',
    title: 'Aetherdrift is complete',
    body:
      'A death race across the Multiverse. Start your engines and build speed toward max-speed bonuses, crew Vehicles and saddle Mounts, and cash in exhaust abilities for one big burst.',
    tryIf: 'fast, aggressive decks and Vehicles',
  },
  {
    id: 'set-woe',
    date: '2026-08-02',
    kind: 'set',
    setCode: 'WOE',
    title: 'Wilds of Eldraine is complete',
    body:
      'A fairy-tale plane of storybook courts. Adventures give each card two uses, Roles enchant your creatures, bargain trades a token for a bigger effect, and Faeries and Rats run wild.',
    tryIf: 'two-for-one value and enchantment-based tricks',
  },
  {
    id: 'mode-ai-multiplayer',
    date: '2026-08-01',
    kind: 'mode',
    title: 'AI players at multiplayer tables',
    body: 'Fill Free-for-All and Two-Headed Giant seats with AI, who build and play their own Commander decks.',
  },
  {
    id: 'mode-commander-pods',
    date: '2026-07-31',
    kind: 'mode',
    title: 'Commander pods',
    body: 'Bring a commander to a three- or four-player pod table.',
  },
  {
    id: 'feature-saved-setups',
    date: '2026-07-31',
    kind: 'feature',
    title: 'Saved setups and rematch',
    body: 'Save a lobby setup to launch it again in one click, and start a rematch just as fast.',
  },
  {
    id: 'mode-cube',
    date: '2026-07-30',
    kind: 'mode',
    title: 'Cube Draft',
    body: 'Build and edit your own cubes, then draft them or play straight from a cube pool.',
  },
  {
    id: 'set-fdn',
    date: '2026-07-27',
    kind: 'set',
    setCode: 'FDN',
    title: 'Foundations is complete',
    body:
      'Magic’s long-running core set: clean, evergreen mechanics and familiar staples, designed as the best place to start.',
    tryIf: 'a clean, classic draft, or learning the game',
  },
  {
    id: 'set-atq',
    date: '2026-07-27',
    kind: 'set',
    setCode: 'ATQ',
    title: 'Antiquities is complete',
    body:
      'The 1994 story of the brothers Urza and Mishra: an all-artifact arms race of golems, war machines and the original Urza lands.',
    tryIf: 'artifacts and Magic history',
  },
  {
    id: 'feature-new-menu',
    date: '2026-07-26',
    kind: 'feature',
    title: 'A new home screen and Help',
    body: 'Three questions get you into a game, and the Help page explains modes, priority and shortcuts.',
  },
  {
    id: 'set-lci',
    date: '2026-07-25',
    kind: 'set',
    setCode: 'LCI',
    title: 'The Lost Caverns of Ixalan is complete',
    body:
      'Ixalan’s underground: descend into the caverns, discover free spells, craft artifacts into new forms, and stampede with Dinosaurs.',
    tryIf: 'exploration, big Dinosaurs and graveyard-depth payoffs',
  },
  {
    id: 'set-tla',
    date: '2026-07-06',
    kind: 'set',
    setCode: 'TLA',
    title: 'Avatar: The Last Airbender is complete',
    body:
      'Avatar: The Last Airbender. Airbend, earthbend, firebend and waterbend across the four nations, with Lessons and Allies at the heart of its decks.',
    tryIf: 'the show, and elemental tricks on every turn',
  },
  {
    id: 'set-fin',
    date: '2026-07-05',
    kind: 'set',
    setCode: 'FIN',
    title: 'Final Fantasy is complete',
    body:
      'Final Fantasy: heroes, summons and Towns from the whole series. Equipment, job-select creatures and big spells give it a classic RPG feel.',
    tryIf: 'RPG flavour, Equipment and legendary heroes',
  },
  {
    id: 'mode-ranked',
    date: '2026-06-28',
    kind: 'mode',
    title: 'Ranked play',
    body: 'Signed-in players earn a separate ELO rating for each game mode.',
  },
  {
    id: 'feature-friends',
    date: '2026-06-28',
    kind: 'feature',
    title: 'Friends, profiles and stats',
    body: 'Add friends, see who is online, and browse your game history, decks and head-to-heads.',
  },
  {
    id: 'set-tmt',
    date: '2026-06-28',
    kind: 'set',
    setCode: 'TMT',
    title: 'Teenage Mutant Ninja Turtles is complete',
    body:
      'Teenage Mutant Ninja Turtles: flood the board with Mutant tokens, swing in extra combats with Alliance, or play tempo by blinking and bouncing your own creatures.',
    tryIf: 'aggressive go-wide decks and pizza-fuelled flavour',
  },
  {
    id: 'set-dsk',
    date: '2026-06-28',
    kind: 'set',
    setCode: 'DSK',
    title: 'Duskmourn: House of Horror is complete',
    body:
      'A haunted house that hunts its guests. Rooms are enchantments that unlock door by door, manifest dread hides creatures face down, and eerie and survival reward braving the night.',
    tryIf: 'horror flavour and enchantment-heavy decks',
  },
  {
    id: 'feature-accounts',
    date: '2026-06-27',
    kind: 'feature',
    title: 'Free accounts',
    body: 'Sign in with a magic link — no password — to keep your decks across devices.',
  },
  {
    id: 'set-ltr',
    date: '2026-06-21',
    kind: 'set',
    setCode: 'LTR',
    title: 'The Lord of the Rings is complete',
    body:
      'The Fellowship’s journey through Middle-earth. The Ring tempts your Ring-bearer, Food fuels the hobbits, and Orc armies amass against you.',
    tryIf: 'Tolkien and legendary characters everywhere',
  },
  {
    id: 'set-sos',
    date: '2026-06-20',
    kind: 'set',
    setCode: 'SOS',
    title: 'Secrets of Strixhaven is complete',
    body:
      'A return to the mage school of Strixhaven, where each college casts its spells differently: Silverquill casualty, Prismari storm, Witherbloom affinity, Lorehold miracles and Quandrix cascade.',
    tryIf: 'instants and sorceries, and decks built around spells',
  },
  {
    id: 'set-big',
    date: '2026-06-18',
    kind: 'set',
    setCode: 'BIG',
    title: 'The Big Score is complete',
    body:
      'Thunder Junction’s bonus sheet of heist loot: powerful artifacts and legendary treasures that turn up in Outlaws boosters.',
    tryIf: 'flashy artifacts in your Thunder Junction drafts',
  },
  {
    id: 'set-otj',
    date: '2026-06-15',
    kind: 'set',
    setCode: 'OTJ',
    title: 'Outlaws of Thunder Junction is complete',
    body:
      'A wild-west heist. Commit crimes by targeting opponents, plot cards to cast them free later, saddle Mounts, and hire Mercenaries.',
    tryIf: 'outlaws, heists and flexible timing',
  },
  {
    id: 'mode-two-headed-giant',
    date: '2026-06-15',
    kind: 'mode',
    title: 'Two-Headed Giant and Team vs. Team',
    body: 'Team up: share a life total and a turn, in casual games or as a tournament format.',
  },
  {
    id: 'mode-momir',
    date: '2026-06-14',
    kind: 'mode',
    title: 'Momir Basic',
    body: 'Sixty basic lands and an avatar that turns mana into a random creature.',
  },
  {
    id: 'mode-free-for-all',
    date: '2026-06-13',
    kind: 'mode',
    title: 'Free-for-All multiplayer',
    body: 'Three or four players at one table, with spectators welcome.',
  },
  {
    id: 'feature-set-completion',
    date: '2026-06-13',
    kind: 'feature',
    title: 'Set Completion',
    body: 'See exactly which cards of every set are playable, set by set, before you pick one to draft.',
  },
  {
    id: 'feature-draft-assist',
    date: '2026-06-09',
    kind: 'feature',
    title: 'Draft and deckbuilding assistance',
    body: 'Optional pick ratings while you draft, and an auto-builder that proposes a deck from your pool.',
  },
  {
    id: 'set-eoe',
    date: '2026-06-08',
    kind: 'set',
    setCode: 'EOE',
    title: 'Edge of Eternities is complete',
    body:
      'Sci-fi Magic: station your creatures into huge Spacecraft, crack Landers for mana, and warp threats in early before they return for good.',
    tryIf: 'spaceships, ramp and sacrifice-heavy decks',
  },
  {
    id: 'set-tdm',
    date: '2026-06-05',
    kind: 'set',
    setCode: 'TDM',
    title: 'Tarkir: Dragonstorm is complete',
    body:
      'Dragons return to Tarkir, and the five three-colour clans — Abzan, Jeskai, Sultai, Mardu and Temur — each fight their own way. Mana fixing is generous, so go big on colours.',
    tryIf: 'three-colour decks and dragons',
  },
  {
    id: 'feature-deck-share-links',
    date: '2026-06-05',
    kind: 'feature',
    title: 'Shareable deck links',
    body: 'Send a deck to a friend as a single link that opens straight in the deckbuilder.',
  },
  {
    id: 'set-inv',
    date: '2026-05-31',
    kind: 'set',
    setCode: 'INV',
    title: 'Invasion is complete',
    body:
      'The classic multicolour block: the Phyrexian invasion of Dominaria, with kicker, domain and gold cards in every pack.',
    tryIf: 'multicolour decks and old-school power',
  },
  {
    id: 'set-dom',
    date: '2026-05-26',
    kind: 'set',
    setCode: 'DOM',
    title: 'Dominaria is complete',
    body:
      'A love letter to Magic’s history. Sagas tell stories over three turns, kicker gives every spell options, and historic rewards legends, artifacts and Sagas.',
    tryIf: 'flexible spells and a well-loved draft format',
  },
  {
    id: 'mode-commander-draft',
    date: '2026-05-16',
    kind: 'mode',
    title: 'Commander Draft and Sealed',
    body: 'Draft or open a pool, pick a commander from it, and play limited Commander.',
  },
  {
    id: 'set-ecl',
    date: '2026-05-08',
    kind: 'set',
    setCode: 'ECL',
    title: 'Lorwyn Eclipsed is complete',
    body:
      'Lorwyn returns with its old tribes — Kithkin, Merfolk, Faeries, Boggarts, Elves and Changelings — plus behold and blight, a darker take on the fairy-tale.',
    tryIf: 'tribal synergies and flash-speed tricks',
  },
  {
    id: 'mode-commander',
    date: '2026-05-08',
    kind: 'mode',
    title: 'Commander',
    body: 'Build a 100-card singleton deck around your commander and play it, with deck-list import and export.',
  },
  {
    id: 'mode-premade-tournaments',
    date: '2026-05-08',
    kind: 'mode',
    title: 'Premade Decks tournaments',
    body: 'Run a tournament where everyone brings their own constructed deck instead of opening boosters.',
  },
  {
    id: 'feature-deckbuilder',
    date: '2026-05-01',
    kind: 'feature',
    title: 'Deckbuilder',
    body: 'Build and save constructed decks from every playable card, with filters for keywords, power and toughness, and sets.',
  },
  {
    id: 'set-blb',
    date: '2026-04-04',
    kind: 'set',
    setCode: 'BLB',
    title: 'Bloomburrow is complete',
    body:
      'A woodland of animal folk. Every two-colour pair is a creature type — Bats, Otters, Frogs, Lizards, Squirrels, Rabbits, Birds, Mice and Raccoons — with forage, offspring and gift.',
    tryIf: 'cute creatures and clear, synergy-driven archetypes',
  },
  {
    id: 'feature-ai-drafters',
    date: '2026-04-02',
    kind: 'feature',
    title: 'AI drafters',
    body: 'Fill empty seats at a draft with AI players, in Booster, Winston and Grid Draft.',
  },
  {
    id: 'mode-vs-ai',
    date: '2026-03-20',
    kind: 'mode',
    title: 'Play against the AI',
    body: 'Nobody online? A built-in AI opponent plays full games against you, any time.',
  },
  {
    id: 'set-ktk',
    date: '2026-03-11',
    kind: 'set',
    setCode: 'KTK',
    title: 'Khans of Tarkir is complete',
    body:
      'Five warring clans, each in three colours: Abzan outlast, Jeskai prowess, Sultai delve, Mardu raid and Temur ferocious, with morph creatures hiding everywhere.',
    tryIf: 'three-colour decks and a classic, beloved draft',
  },
  {
    id: 'set-lgn',
    date: '2026-03-04',
    kind: 'set',
    setCode: 'LGN',
    title: 'Legions is complete',
    body:
      'The only set made entirely of creatures: Slivers share their abilities with each other, morph hides every threat face down, and provoke forces blocks.',
    tryIf: 'creature-heavy tribal battles',
  },
  {
    id: 'set-scg',
    date: '2026-03-03',
    kind: 'set',
    setCode: 'SCG',
    title: 'Scourge is complete',
    body:
      'The Onslaught block’s finale: Dragons rise, storm copies spells for each one before them, and landcycling turns big creatures into lands when you need them.',
    tryIf: 'tribal battles and big creatures',
  },
  {
    id: 'mode-winston-grid',
    date: '2026-02-28',
    kind: 'mode',
    title: 'Winston Draft and Grid Draft',
    body: 'Two drafting formats built for two players.',
  },
  {
    id: 'feature-replays',
    date: '2026-02-18',
    kind: 'feature',
    title: 'Game replays',
    body: 'Rewatch your games turn by turn with a timeline scrubber.',
  },
  {
    id: 'set-ons',
    date: '2026-02-16',
    kind: 'set',
    setCode: 'ONS',
    title: 'Onslaught is complete',
    body:
      'A tribal war on Otaria: Goblins, Elves, Clerics, Beasts and Soldiers each have a deck, and morph hides every creature face down until the right moment.',
    tryIf: 'tribal decks and bluffing with face-down creatures',
  },
  {
    id: 'mode-booster-draft',
    date: '2026-01-31',
    kind: 'mode',
    title: 'Booster Draft',
    body: 'Draft with friends, build from your picks, and play it out as a tournament.',
  },
  {
    id: 'feature-spectating',
    date: '2026-01-30',
    kind: 'feature',
    title: 'Spectate live games',
    body: 'Watch any game in progress, targeting arrows and all.',
  },
  {
    id: 'mode-sealed',
    date: '2026-01-27',
    kind: 'mode',
    title: 'Sealed tournaments',
    body: 'Open boosters, build a deck, and play rounds with standings — spectators welcome.',
  },
  {
    id: 'set-por',
    date: '2026-01-24',
    kind: 'set',
    setCode: 'POR',
    title: 'Portal is complete',
    body:
      'Magic’s original starter set: simple creatures, sorcery-speed spells and no complex rules. The first fully playable set here.',
    tryIf: 'learning Magic, or a calm game of creature combat',
  },
]
