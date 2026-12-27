import { useState, useMemo } from 'react'
import type { SealedCardInfo } from '@/types'
import { ManaSymbol } from '../ui/ManaSymbols'
import { getCdnArtCropUrl, getScryfallArtCropUrl } from '@/utils/cardImages'
import ls from './limitedScreen.module.css'

/**
 * Archetype definition for a set's draft strategy.
 */
export interface Archetype {
  readonly name: string
  /** Mana color symbols, e.g. ['W', 'U'] */
  readonly colors: readonly string[]
  readonly description: string
  /** Creature subtypes this archetype cares about, e.g. ['Wizard'] */
  readonly creatureTypes?: readonly string[]
  /**
   * Exact name of a card that represents this archetype. Its Scryfall art crop
   * is painted as the tile backdrop. Omit (or use a card that fails to resolve)
   * to fall back to a color-identity gradient.
   */
  readonly keyCard?: string
  /**
   * Scryfall set code whose printing of `keyCard` supplies the art, for sets that reprint
   * cards under new art (OM1 reprints SPM). Omit to take Scryfall's default printing.
   */
  readonly keyCardSet?: string
}

interface SetSynergies {
  readonly setCode: string
  readonly setName: string
  readonly archetypes: readonly Archetype[]
}

/**
 * Static synergy data for each supported set.
 *
 * Trimmed to the defining archetypes per set — kept in lockstep with the AI
 * deckbuilder's `SetArchetypes.kt`. `keyCard` only names a card whose exact
 * Scryfall name is known and representative; otherwise the tile uses a gradient.
 */
const SET_SYNERGIES: Record<string, SetSynergies> = {
  JMP: {
    setCode: 'JMP',
    setName: 'Jumpstart',
    archetypes: [
      {
        name: 'Flying patrol',
        colors: ['W', 'U'],
        keyCard: 'Inniaz, the Gale Force',
        description: 'Lead with cheap fliers to get Inniaz attacking in a group of three. Steel-Plume Marshal makes even the smallest birds hit hard.',
      },
      {
        name: 'Milling',
        colors: ['U', 'B'],
        keyCard: 'Bruvac the Grandiloquent',
        description: 'Block with Wall of Lost Thoughts and use Thought Collapse to answer threats. Bruvac doubles the number of cards milled by both.',
      },
      {
        name: 'Sacrifice and drain',
        colors: ['B', 'R'],
        keyCard: 'Blood Artist',
        description: 'Turn Goblin tokens into damage with Barrage of Expendables. Blood Artist drains life for every creature that dies, including opposing blockers.',
      },
      {
        name: 'Fight for cards',
        colors: ['R', 'G'],
        keyCard: 'Neyith of the Dire Hunt',
        description: 'Force blocks with Neyith or start a fight with Savage Stomp. Draw into another large attacker when the first one meets resistance.',
      },
      {
        name: 'Growing army',
        colors: ['G', 'W'],
        keyCard: 'Ironroot Warlord',
        description: 'Fill the board with Release the Dogs, then attack with Champion of Lambholt. Ironroot Warlord gives you another token whenever you have mana to spare.',
      },
      {
        name: 'Life and counters',
        colors: ['W', 'B'],
        keyCard: 'Bloodbond Vampire',
        description: 'Gain life in small bursts with Vampire Neonate and Healer’s Hawk. Each gain grows Bloodbond Vampire and helps you win a race.',
      },
      {
        name: 'Spells and tempo',
        colors: ['U', 'R'],
        keyCard: 'Living Lightning',
        description: 'Trade Living Lightning for an attacker to recover a spell. Use cheap damage or bounce to clear a path for Lightning Visionary.',
      },
      {
        name: 'Graveyard value',
        colors: ['B', 'G'],
        keyCard: 'Mire Triton',
        description: 'Mire Triton buys time and fills your graveyard. Return Ravenous Chupacabra with Eternal Taskmaster to deal with the next threat.',
      },
      {
        name: 'Wide attacks',
        colors: ['R', 'W'],
        keyCard: 'Goblin Rally',
        description: 'Make a crowd of attackers with Goblin Rally and Raise the Alarm. Save Inspired Charge for the turn your opponent runs out of blockers.',
      },
      {
        name: 'Big creatures and draw',
        colors: ['G', 'U'],
        keyCard: 'Soul of the Harvest',
        description: 'Use Elves to cast expensive threats early. Soul of the Harvest draws you another card when a nontoken creature enters, and blue fliers can finish a stalled game.',
      },
    ],
  },
  J22: {
    setCode: 'J22',
    setName: 'Jumpstart 2022',
    archetypes: [
      {
        name: 'Blink Value',
        colors: ['W', 'U'],
        keyCard: 'Preston, the Vanisher',
        description: 'Reuse enter-the-battlefield abilities with blink and bounce effects. Evasive creatures finish the game while each return to the battlefield earns more value.',
      },
      {
        name: 'Draw and Attrition',
        colors: ['U', 'B'],
        keyCard: 'Biblioplex Kraken',
        description: 'Use blue card draw to keep black removal flowing and trade resources until the opponent runs out. Evasive threats and graveyard recursion close the game.',
      },
      {
        name: 'Sacrifice and Raid',
        colors: ['B', 'R'],
        keyCard: 'Spark Reaper',
        description: 'Turn expendable creatures into sacrifice fodder and death-trigger value. Red attackers and burn keep pressure on while black creatures profit from the trades.',
      },
      {
        name: 'Ferocious Ramp',
        colors: ['R', 'G'],
        keyCard: 'Rampaging Growth',
        description: 'Ramp into large creatures, then use red burn to clear their path. Power-based rewards and trample help turn a single big attacker into a decisive threat.',
      },
      {
        name: 'Counters and Tokens',
        colors: ['G', 'W'],
        keyCard: 'Iridescent Hornbeetle',
        description: 'Build a wide board with creature tokens and grow it with +1/+1 counters. White team boosts and green counter payoffs turn small creatures into a threatening army.',
      },
      {
        name: 'Life Gain and Drain',
        colors: ['W', 'B'],
        keyCard: 'Marauding Blight-Priest',
        description: 'Pair white life gain with black drain rewards to pull ahead in a race. Defensive creatures buy time while repeated life-gain triggers wear the opponent down.',
      },
      {
        name: 'Spells and Cycling',
        colors: ['U', 'R'],
        keyCard: 'Thermo-Alchemist',
        description: 'Combine card draw and cycling with creatures that reward casting spells. Cheap interaction keeps attackers clear while repeated spell triggers add damage.',
      },
      {
        name: 'Morbid Recursion',
        colors: ['B', 'G'],
        keyCard: 'Reaper from the Abyss',
        description: 'Trade creatures to enable morbid rewards and recover threats from the graveyard. Tokens and death payoffs help sustain a steady stream of creatures.',
      },
      {
        name: 'Equipment Aggro',
        colors: ['R', 'W'],
        keyCard: 'Danitha Capashen, Paragon',
        description: 'Equip efficient attackers and keep attacking with combat tricks and burn as backup. First strike and other combat abilities make equipment especially effective.',
      },
      {
        name: 'Ramp and Big Spells',
        colors: ['G', 'U'],
        keyCard: 'Kenessos, Priest of Thassa',
        description: 'Use green mana acceleration to cast large threats while blue draw and scry find the next one. Bounce and defensive creatures buy time for expensive finishers.',
      },
    ],
  },
  POR: {
    setCode: 'POR',
    setName: 'Portal',
    archetypes: [
      {
        name: 'White Weenie',
        colors: ['W'],
        keyCard: 'Charging Paladin',
        description: 'Small efficient creatures with combat bonuses. Go wide with cheap soldiers and pump effects to overwhelm before your opponent stabilizes.',
      },
      {
        name: 'Blue Flyers',
        colors: ['U'],
        keyCard: 'Storm Crow',
        description: 'Evasive flying creatures backed by card draw sorceries. A tempo-oriented strategy that wins in the air.',
      },
      {
        name: 'Black Control',
        colors: ['B'],
        keyCard: 'Cackling Fiend',
        description: 'Creature removal sorceries and drain effects paired with midrange creatures. Grind opponents out with efficient answers.',
      },
      {
        name: 'Red Aggro',
        colors: ['R'],
        keyCard: 'Anaba Bodyguard',
        description: 'Aggressive cheap creatures and direct damage sorceries to burn the opponent out before they can set up defenses.',
      },
      {
        name: 'Green Stompy',
        colors: ['G'],
        keyCard: 'Spined Wurm',
        description: 'Large efficient creatures that overpower opponents through raw stats and size. Simple but effective.',
      },
    ],
  },
  LEG: {
    setCode: 'LEG',
    setName: 'Legends',
    archetypes: [
      {
        name: 'Banding Skies',
        colors: ['W', 'U'],
        keyCard: 'Hunding Gjornersen',
        description: "White banding creatures and blue fliers hold the ground while evasive attackers chip in. Heavy legends like Hunding Gjornersen and Jedit Ojanen top the curve and end the game.",
      },
      {
        name: 'Legendary Control',
        colors: ['U', 'B'],
        keyCard: 'Ramirez DePietro',
        description: "Blue counterspells and bounce plus black removal grind the opponent out of threats. Big legends like Ramirez DePietro and Princess Lucrezia close once the board is under control.",
      },
      {
        name: 'Landwalk Aggro',
        colors: ['B', 'R'],
        keyCard: 'Barktooth Warbeard',
        description: "Aggressive black and red creatures, landwalkers among them, push damage early while burn clears blockers. Tor Wauki picks off blockers so Barktooth Warbeard can finish the game.",
      },
      {
        name: 'Rampage Stompy',
        colors: ['R', 'G'],
        keyCard: 'Jerrard of the Closed Fist',
        description: "Big green and red bodies with rampage punish double blocks and trample through defences. Ramp into Marhault Elsdragon and Jerrard of the Closed Fist and attack every turn.",
      },
      {
        name: 'Legendary Midrange',
        colors: ['G', 'W'],
        keyCard: 'Sir Shandlar of Eberyn',
        description: "Efficient green creatures and white protection build a sturdy midrange board. Sir Shandlar, Lord Magnus and Torsten Von Ursus outclass the opponent's creatures in the late game.",
      },
    ],
  },
  TOR: {
    setCode: 'TOR',
    setName: 'Torment',
    archetypes: [
      {
        name: 'Swamps',
        colors: ['B'],
        keyCard: 'Mind Sludge',
        description: "Play as many Swamps as you can. Mind Sludge makes your opponent discard a card for each one, and Cabal Coffers turns them into extra black mana to grow a creature wearing Shade's Form.",
      },
      {
        name: 'Guarded Fliers',
        colors: ['W', 'U'],
        keyCard: 'Hydromorph Gull',
        description: 'Attack in the air with Mystic Familiar and Skywing Aven. When a removal spell targets one of your other creatures, sacrifice Hydromorph Gull to counter it.',
      },
      {
        name: 'Early Threshold',
        colors: ['U', 'B'],
        keyCard: 'Boneshard Slasher',
        description: 'Discard spare cards to Putrid Imp or Compulsion until your graveyard holds seven. Boneshard Slasher then attacks as a 3/3 flier for two mana, but you sacrifice it if anything targets it.',
      },
      {
        name: 'Nightmares',
        colors: ['B', 'R'],
        creatureTypes: ['Nightmare'],
        keyCard: 'Faceless Butcher',
        description: 'Exile a blocker with Faceless Butcher, take a card with Mesmeric Fiend and slow your opponent down with Petravark. They get everything back when the Nightmares leave, so clear the way with burn and win quickly.',
      },
      {
        name: 'Threshold Charge',
        colors: ['R', 'G'],
        keyCard: 'Centaur Chieftain',
        description: 'Trade creatures and cast burn until your graveyard holds seven cards. Pardic Arsonist then enters with 3 damage for any target, and Centaur Chieftain gives your team +1/+1 and trample.',
      },
      {
        name: 'Protection from Black',
        colors: ['G', 'W'],
        keyCard: 'Anurid Scavenger',
        description: 'Send Anurid Scavenger past black blockers, and keep a card in your graveyard each upkeep to feed it. Strength of Isolation gives another attacker the same protection.',
      },
      {
        name: 'Flashback Removal',
        colors: ['W', 'B'],
        keyCard: 'Crippling Fatigue',
        description: "Get two uses out of each Crippling Fatigue and Spirit Flare. Each flashback costs 3 life, so Teroh's Faithful pays for one by itself.",
      },
      {
        name: 'Madness Burn',
        colors: ['U', 'R'],
        keyCard: 'Violent Eruption',
        description: 'Turn spare lands into fresh cards with Compulsion. Discard Violent Eruption instead and you can draw a card and split 4 damage between blockers for five mana.',
      },
      {
        name: 'Graveyard Returns',
        colors: ['B', 'G'],
        keyCard: 'Restless Dreams',
        description: 'Trade creatures early, then get them back with Restless Dreams or Cabal Surgeon. Discard Basking Rootwalla to pay for Restless Dreams and you can cast the Rootwalla for free.',
      },
      {
        name: 'Fliers and Fire',
        colors: ['R', 'W'],
        keyCard: 'Aven Trooper',
        description: 'Attack in the air with Mystic Familiar and Aven Trooper while burn clears the way. Discard Fiery Temper to the Trooper to cast it for one red mana and grow the Trooper too.',
      },
      {
        name: 'Madness Creatures',
        colors: ['G', 'U'],
        keyCard: 'Arrogant Wurm',
        description: 'Discard Arrogant Wurm to Aquamoeba and cast it for three mana, even during the opposing turn. Basking Rootwalla costs nothing that way, and Circular Logic costs one blue mana.',
      },
    ],
  },
  JUD: {
    setCode: 'JUD',
    setName: 'Judgment',
    archetypes: [
      {
        name: 'Phantom Counters',
        colors: ['G', 'W'],
        keyCard: 'Phantom Nomad',
        description: 'Give Phantom Nomad another +1/+1 counter with Ironshell Beetle. Enchant it with Elephant Guide to keep it attacking even after its counters run out.',
      },
      {
        name: 'Birds',
        colors: ['W', 'U'],
        creatureTypes: ['Bird'],
        keyCard: "Soulcatchers' Aerie",
        description: "Follow Suntail Hawk with Aven Fogbringer and race in the air. Count opposing Birds before playing Soulcatchers' Aerie, since its bonus helps them too.",
      },
      {
        name: 'Flying Bears',
        colors: ['G', 'U'],
        keyCard: 'Grizzly Fate',
        description: 'Fill your graveyard with Mental Note to get four Bears from Grizzly Fate. Discard Wonder to Hapless Researcher and keep an Island in play to fly over blockers.',
      },
      {
        name: 'Tokens and Burn',
        colors: ['R', 'W'],
        keyCard: 'Battle Screech',
        description: 'Attack with the Birds from Battle Screech and use Lava Dart to pick off small fliers. Cast Lead Astray before blocks to tap two creatures and push through the last few points.',
      },
      {
        name: 'Trample and First Strike',
        colors: ['R', 'G'],
        keyCard: 'Giant Warthog',
        description: 'Use Harvester Druid to cast Giant Warthog a turn early. Sacrifice Liberated Dwarf after blocks to let the Warthog trample over a 5/5 and survive with first strike.',
      },
      {
        name: 'Threshold Fliers',
        colors: ['U', 'B'],
        keyCard: 'Toxic Stench',
        description: 'Attack with Wormfang Drake while Mental Note fills your graveyard. At seven cards, Toxic Stench can take down even the biggest nonblack flier.',
      },
    ],
  },
  ONS: {
    setCode: 'ONS',
    setName: 'Onslaught',
    archetypes: [
      {
        name: 'Goblins',
        colors: ['B', 'R'],
        creatureTypes: ['Goblin'],
        keyCard: 'Sparksmith',
        description: 'Red aggression paired with black removal. Goblin tribal synergies create explosive starts backed by efficient creature destruction.',
      },
      {
        name: 'Clerics',
        colors: ['W', 'B'],
        creatureTypes: ['Cleric'],
        keyCard: 'Battlefield Medic',
        description: 'White Clerics defend and heal while black Clerics drain life. The tribe rewards a slow, grinding game plan built on incremental advantages.',
      },
      {
        name: 'Beasts',
        colors: ['R', 'G'],
        creatureTypes: ['Beast'],
        keyCard: 'Krosan Tusker',
        description: 'Green\'s large beasts combined with red removal create a midrange deck that wins through creature quality and raw combat dominance.',
      },
      {
        name: 'Elves',
        colors: ['G'],
        creatureTypes: ['Elf'],
        keyCard: 'Timberwatch Elf',
        description: 'Elves generate mana, gain life, and pump each other. The more Elves you draft, the stronger every individual Elf becomes.',
      },
      {
        name: 'Soldiers / Flyers',
        colors: ['W', 'U'],
        creatureTypes: ['Soldier', 'Bird'],
        keyCard: 'Gustcloak Harrier',
        description: 'Cheap evasive flyers and Soldier tribal put opponents on a fast clock. A tempo-aggro deck that races on the ground and in the air.',
      },
      {
        name: 'Morph',
        colors: ['U', 'G'],
        keyCard: 'Willbender',
        description: 'Face-down creatures conceal deadly surprises. Keep your opponent guessing while you set up devastating flip triggers and tempo plays.',
      },
    ],
  },
  LGN: {
    setCode: 'LGN',
    setName: 'Legions',
    archetypes: [
      {
        name: 'Slivers',
        colors: ['W', 'U', 'B', 'R', 'G'],
        creatureTypes: ['Sliver'],
        keyCard: 'Ward Sliver',
        description: 'Every Sliver shares its abilities with all others. A risky but powerful tribal strategy — if the pieces come together, the hive is unstoppable.',
      },
      {
        name: 'Goblins',
        colors: ['B', 'R'],
        creatureTypes: ['Goblin'],
        keyCard: 'Gempalm Incinerator',
        description: 'Morph Goblins provide rare removal in a removal-starved set. Amplify lords reward drafting Goblins aggressively for explosive starts.',
      },
      {
        name: 'Soldiers / Flyers',
        colors: ['W', 'U'],
        creatureTypes: ['Soldier', 'Bird'],
        keyCard: 'Gempalm Avenger',
        description: 'Soldiers and Birds combine for a tempo-evasion strategy. Fly over stalled boards while tribal lords pump your ground forces.',
      },
      {
        name: 'Clerics',
        colors: ['W', 'B'],
        creatureTypes: ['Cleric'],
        keyCard: 'Daru Spiritualist',
        description: 'The cleric synergy engine continues. In an all-creature set with no removal spells, the lifegain/drain plan is even more dominant.',
      },
      {
        name: 'Elves',
        colors: ['G', 'W'],
        creatureTypes: ['Elf'],
        keyCard: 'Wirewood Channeler',
        description: 'Elf lords that tap to pump make every Elf a threat. Amplify and provoke create an engine of growth that overwhelms with sheer numbers.',
      },
    ],
  },
  SCG: {
    setCode: 'SCG',
    setName: 'Scourge',
    archetypes: [
      {
        name: 'Dragons',
        colors: ['R'],
        creatureTypes: ['Dragon'],
        keyCard: 'Rorix Bladewing',
        description: 'Dedicated Dragon tribal support rewards these devastating flying threats. High mana costs are a feature, not a bug.',
      },
      {
        name: 'Goblins',
        colors: ['B', 'R'],
        creatureTypes: ['Goblin'],
        keyCard: 'Goblin Warchief',
        description: 'Black removal plus Goblin tribal synergies. Storm spells can steal games out of nowhere.',
      },
      {
        name: 'Wizards',
        colors: ['U', 'R'],
        creatureTypes: ['Wizard'],
        keyCard: 'Mistform Ultimus',
        description: 'Draw cards proportional to your highest mana cost for massive card advantage. Wizard synergies from the block still anchor the deck.',
      },
      {
        name: 'Landcycling',
        colors: ['W', 'G'],
        keyCard: 'Eternal Dragon',
        description: 'Landcycling creatures fix your mana early and provide large bodies late. Smooths draws across multiple colors.',
      },
      {
        name: 'Ramp',
        colors: ['U', 'G'],
        keyCard: 'Root Elemental',
        description: 'Ramp into large green creatures, then leverage their high mana cost for powerful draw spells. Bury opponents in card advantage.',
      },
    ],
  },
  MRD: {
    setCode: 'MRD',
    setName: 'Mirrodin',
    archetypes: [
      {
        name: 'Affinity',
        colors: ['U'],
        keyCard: 'Somber Hoverguard',
        description: 'Flood the board with cheap artifacts, then cast Frogmite, Myr Enforcer and Somber Hoverguard for a fraction of their printed cost. The format\'s defining deck — count artifacts, not lands.',
      },
      {
        name: 'Equipment Aggro',
        colors: ['W'],
        creatureTypes: ['Cat'],
        keyCard: 'Bonesplitter',
        description: 'Cheap Leonin bodies plus Bonesplitter and Leonin Scimitar. Equipment survives removal and moves on to the next creature, so trades never cost you the beatdown.',
      },
      {
        name: 'Skyhunter Skies',
        colors: ['W', 'U'],
        creatureTypes: ['Cat', 'Drone'],
        keyCard: 'Leonin Skyhunter',
        description: 'Evasive fliers wearing Equipment. Nothing on the ground matters once a Leonin Skyhunter is carrying a Bonesplitter and blue is holding the board back.',
      },
      {
        name: 'Nim Sacrifice',
        colors: ['B', 'R'],
        creatureTypes: ['Zombie'],
        keyCard: 'Disciple of the Vault',
        description: 'Nim creatures grow with every artifact you control, and Disciple of the Vault turns each one you sacrifice into damage. Your own artifacts dying is the payoff, not the cost.',
      },
      {
        name: 'Artifact Demolition',
        colors: ['R', 'G'],
        creatureTypes: ['Elf', 'Beast'],
        keyCard: 'Electrostatic Bolt',
        description: 'Shatter effects and Tel-Jilad hate punish a format built out of artifacts, while red removal clears the way for green\'s oversized bodies.',
      },
      {
        name: 'Myr Ramp',
        colors: ['G'],
        creatureTypes: ['Myr'],
        keyCard: 'Copper Myr',
        description: 'Myr and Talismans accelerate you past the aggro decks and fix a splash, then dump the set\'s biggest artifacts a turn or two early.',
      },
    ],
  },
  CHK: {
    setCode: 'CHK',
    setName: 'Champions of Kamigawa',
    archetypes: [
      {
        name: 'Bushido Samurai',
        colors: ['R', 'W'],
        creatureTypes: ['Samurai'],
        keyCard: 'Takeno, Samurai General',
        description: "Bushido Samurai and Kitsune clerics win combat on the attack, growing whenever they block or become blocked. Cheap removal like Yamabushi's Flame clears the way while Konda's Hatamoto and Samurai of the Pale Curtain hold the line.",
      },
      {
        name: 'Soratami Skies',
        colors: ['W', 'U'],
        creatureTypes: ['Moonfolk'],
        keyCard: 'Soratami Mirror-Guard',
        description: "Moonfolk fliers return your own lands to hand to fuel their abilities, Mothrider Samurai joins them in the air and Kami of Ancient Law holds the ground. Tap down blockers, hold up Hisoka's Defiance and peck the opponent out of the sky.",
      },
      {
        name: 'Arcane Splice',
        colors: ['U', 'R'],
        keyCard: 'Glacial Ray',
        description: 'Splice Glacial Ray and other Arcane spells onto each other so every instant does double duty, and let spiritcraft creatures trigger off each one. Burn and bounce keep the board clear until the card advantage buries the opponent.',
      },
      {
        name: 'Rats and Ogres',
        colors: ['B', 'R'],
        creatureTypes: ['Rat', 'Ogre'],
        keyCard: 'Nezumi Cutthroat',
        description: 'Fearsome Nezumi Rats and Akki Goblins attack early and trade freely, while hard-hitting Ogres and removal like Rend Flesh and Glacial Ray clear the way. A fast, aggressive deck that punishes slow starts.',
      },
      {
        name: 'Soulshift Spirits',
        colors: ['B', 'G'],
        creatureTypes: ['Spirit'],
        keyCard: 'Thousand-legged Kami',
        description: 'Every Spirit that dies with soulshift returns a smaller Spirit from your graveyard to hand, so trades always come out ahead. Grind the opponent down with removal and a steady stream of recycled Kami.',
      },
      {
        name: 'Snake Ramp',
        colors: ['G'],
        creatureTypes: ['Snake'],
        keyCard: 'Sakura-Tribe Elder',
        description: "Orochi Snakes and Kodama's Reach accelerate into huge Spirits, Hondens and Myojin. Pair with any color for removal while the big green threats take over the late game.",
      },
    ],
  },
  RAV: {
    setCode: 'RAV',
    setName: 'Ravnica: City of Guilds',
    archetypes: [
      {
        name: 'Boros Radiance',
        colors: ['R', 'W'],
        creatureTypes: ['Soldier'],
        keyCard: 'Boros Swiftblade',
        description: 'Cheap double strikers, fliers and haste punish every stumble, while radiance spells like Lightning Helix and Galvanic Arc double as removal and reach. Curve out and never stop attacking.',
      },
      {
        name: 'Selesnya Convoke',
        colors: ['G', 'W'],
        creatureTypes: ['Saproling'],
        keyCard: 'Selesnya Guildmage',
        description: 'Go wide with Saprolings and cheap creatures, then tap the team to convoke big spells out a turn early. Rally the Righteous and Glare of Subdual turn a board of 1/1s into a lock or a lethal alpha strike.',
      },
      {
        name: 'Golgari Dredge',
        colors: ['B', 'G'],
        creatureTypes: ['Saproling'],
        keyCard: 'Golgari Grave-Troll',
        description: 'Dredge replaces draws with the best cards in your graveyard, so every trade feeds the engine. Removal and Saproling fodder grind the game long enough for Grave-Troll-sized threats to take over.',
      },
      {
        name: 'Dimir Transmute',
        colors: ['U', 'B'],
        keyCard: 'Dimir Guildmage',
        description: 'Transmute tutors for the exact answer or bomb you need while removal and card draw keep the board clear. Evasive threats and milling offer a second way to win the long game.',
      },
    ],
  },
  GPT: {
    setCode: 'GPT',
    setName: 'Guildpact',
    archetypes: [
      {
        name: 'Orzhov Haunt',
        colors: ['W', 'B'],
        keyCard: 'Agent of Masks',
        description: 'Trade creatures to set up haunt, then use a Rusalka to sacrifice the haunted creature when the second effect matters most. Blind Hunter and Agent of Masks drain away the last few points.',
      },
      {
        name: 'Izzet Replicate',
        colors: ['U', 'R'],
        keyCard: 'Gelectrode',
        description: 'Cast cheap spells to untap Gelectrode and pump Wee Dragonauts. Spend extra mana on replicate to clear several blockers with one card.',
      },
      {
        name: 'Gruul Bloodthirst',
        colors: ['R', 'G'],
        keyCard: 'Skarrgan Skybreaker',
        description: 'Send in an evasive attacker or use burn before casting a bloodthirst creature. Skarrgan Skybreaker can turn its extra power into the last six points of damage.',
      },
    ],
  },
  DIS: {
    setCode: 'DIS',
    setName: 'Dissension',
    archetypes: [
      {
        name: 'Azorius Forecast',
        colors: ['W', 'U'],
        keyCard: 'Sky Hussar',
        description: 'Azorius First-Wing, Freewind Equenaut and Mistral Charger attack in the air while Minister of Impediments and Plumes of Peace hold back the best ground creature. Forecast cards such as Sky Hussar and Paladin of Prahv earn something every upkeep before you ever cast them.',
      },
      {
        name: 'Rakdos Hellbent',
        colors: ['B', 'R'],
        keyCard: 'Twinstrike',
        description: 'Empty your hand fast with Drekavac and Rakdos Guildmage\'s discard ability, then get the hellbent bonus on Demon\'s Jester, Cackling Flames and Twinstrike. Seal of Fire, Wrecking Ball and Rakdos Ickspitter clear the way in an aggressive deck that ends games before the empty hand matters.',
      },
      {
        name: 'Simic Graft',
        colors: ['G', 'U'],
        keyCard: 'Plaxcaster Frogling',
        description: 'Graft creatures such as Plaxcaster Frogling and Cytoplast Root-Kin hand their +1/+1 counters to whatever you play next. Every creature carrying a counter can then regenerate with Sporeback Troll or fly with Helium Squirter, and Assault Zeppelid closes the game in the air.',
      },
    ],
  },
  LRW: {
    setCode: 'LRW',
    setName: 'Lorwyn',
    archetypes: [
      {
        name: 'Kithkin',
        colors: ['G', 'W'],
        creatureTypes: ['Kithkin'],
        keyCard: 'Wizened Cenn',
        description: 'Swarm the board with small Kithkin and pump them with lords. Cheap bodies and team buffs overwhelm opponents before the bigger tribes get going.',
      },
      {
        name: 'Merfolk',
        colors: ['W', 'U'],
        creatureTypes: ['Merfolk'],
        keyCard: 'Sygg, River Guide',
        description: 'Merfolk tap and untap each other, dodge removal with protection, and slip through with islandwalk. A tempo deck that wins with lords and evasive pressure.',
      },
      {
        name: 'Faeries',
        colors: ['U', 'B'],
        creatureTypes: ['Faerie'],
        keyCard: 'Scion of Oona',
        description: "Flash in fliers at the end of the opponent's turn and ambush attackers. Scion of Oona pumps and protects the flock while the Faeries peck the opponent out of the sky.",
      },
      {
        name: 'Elves',
        colors: ['B', 'G'],
        creatureTypes: ['Elf'],
        keyCard: "Wren's Run Vanquisher",
        description: 'Elves reward you for revealing and controlling more Elves, with deathtouch and discard backing up a midrange curve. Changelings count as Elves too.',
      },
      {
        name: 'Goblins',
        colors: ['B', 'R'],
        creatureTypes: ['Goblin'],
        keyCard: 'Wort, Boggart Auntie',
        description: 'Boggarts attack early, trade freely, and come back from the graveyard. Boggart Shenanigans pings the opponent whenever one dies, so every chump block still deals damage.',
      },
      {
        name: 'Giants',
        colors: ['R', 'W'],
        creatureTypes: ['Giant'],
        keyCard: 'Brion Stoutarm',
        description: "Survive the early turns, then drop Giants that dominate the ground. Crush Underfoot and Thundercloud Shaman hit harder with Giants on the table, and Brion Stoutarm flings them at the opponent's face.",
      },
      {
        name: 'Elementals',
        colors: ['U', 'R'],
        creatureTypes: ['Elemental'],
        keyCard: 'Mulldrifter',
        description: 'Evoke Elementals for a cheap one-shot effect or hardcast them for card advantage on a body. Flamekin reach and Mulldrifter card flow power a flexible tempo-value deck.',
      },
      {
        name: 'Treefolk',
        colors: ['G'],
        creatureTypes: ['Treefolk'],
        keyCard: 'Timber Protector',
        description: 'Towering Treefolk with huge toughness wall up the ground while lords and Treefolk payoffs turn them into threats. Pair with any color for removal or tricks.',
      },
    ],
  },
  VIS: {
    setCode: 'VIS',
    setName: 'Visions',
    archetypes: [
      {
        name: 'Vigilant Fliers',
        colors: ['W', 'U'],
        keyCard: 'Tempest Drake',
        description: "Tempest Drake attacks in the air and stays back to block. Use Jamuraan Lion and Man-o'-War to clear the way for your smaller fliers.",
      },
      {
        name: 'Spell Tax',
        colors: ['U', 'B'],
        keyCard: 'Mundungu',
        description: 'Mundungu makes tapping out risky. Use Undo to return two creatures, then keep Mundungu untapped to counter one as your opponent tries to rebuild.',
      },
      {
        name: 'Land Denial',
        colors: ['B', 'R'],
        keyCard: 'Army Ants',
        description: "Open with Fallen Askari and Suq'Ata Lancer, then trade spare lands with Army Ants to keep expensive blockers off the table. Save Fireblast to finish the race.",
      },
      {
        name: 'Stampede',
        colors: ['R', 'G'],
        keyCard: 'Simoon',
        description: 'Curve River Boa into larger attackers. Once blockers are declared, Simoon lets smaller attackers trade up and can clear several blockers at once.',
      },
      {
        name: 'Creature Combat',
        colors: ['G', 'W'],
        keyCard: "Scalebane's Elite",
        description: "Attack with Scalebane's Elite, then return a tapped Forest with Quirion Ranger to untap it for defence. The Ranger can also let Jamuraan Lion stop a second blocker.",
      },
    ],
  },
  HML: {
    setCode: 'HML',
    setName: 'Homelands',
    archetypes: [
      {
        name: 'Serra’s Skies',
        colors: ['W', 'U'],
        keyCard: 'Serra Aviary',
        description: 'Use Wall of Kelp to hold the ground. Attack with Mesa Falcon and Sea Sprite, and count opposing flyers before casting Serra Aviary.',
      },
      {
        name: 'Sengir Control',
        colors: ['U', 'B'],
        keyCard: 'Giant Oyster',
        description: 'Trap a tapped attacker with Giant Oyster. Add counters with Torture to bring it down faster.',
      },
      {
        name: 'Ping and Punish',
        colors: ['B', 'R'],
        keyCard: 'Anaba Shaman',
        description: 'Let Sengir Bats damage a blocker. Finish it off with Anaba Shaman or Dry Spell so the Bats grow.',
      },
      {
        name: 'Minotaur Assault',
        colors: ['R', 'G'],
        keyCard: 'Anaba Spirit Crafter',
        description: 'Build around Anaba Bodyguard and Anaba Shaman. Use Shrink to keep a Minotaur alive in combat.',
      },
      {
        name: 'Forest Patrol',
        colors: ['G', 'W'],
        keyCard: 'Willow Priestess',
        description: 'Put Willow Faerie or Faerie Noble into play at the end of the opponent’s turn. Protect the ground with Abbey Matron.',
      },
    ],
  },
  ALL: {
    setCode: 'ALL',
    setName: 'Alliances',
    archetypes: [
      {
        name: 'Air and Ambush',
        colors: ['W', 'U'],
        keyCard: 'Energy Arc',
        description: 'Attack with Wild Aesthir and Storm Crow. Save Energy Arc to untap your team and stop a counterattack.',
      },
      {
        name: 'Library Control',
        colors: ['U', 'B'],
        keyCard: "Lim-D\u00fbl's Vault",
        description: 'Use Stench of Decay to clear small attackers. Find the answer you need with Lim-Dûl’s Vault and draw it with Soldevi Sage.',
      },
      {
        name: 'Discard and Return',
        colors: ['B', 'R'],
        keyCard: "Lim-D\u00fbl's Paladin",
        description: 'Discard Death Spark to keep Lim-Dûl’s Paladin in play. Arrange a creature above the Spark to get it back.',
      },
      {
        name: 'Trample Rush',
        colors: ['R', 'G'],
        keyCard: 'Surge of Strength',
        description: 'Send in Gorilla Berserkers and Yavimaya Ants. Save Surge of Strength until the opponent commits their blockers.',
      },
      {
        name: 'Build a Band',
        colors: ['G', 'W'],
        keyCard: "Nature's Blessing",
        description: 'Turn spare lands into counters with Nature’s Blessing. Give a creature banding so you can assign combat damage on defense.',
      },
    ],
  },
  MIR: {
    setCode: 'MIR',
    setName: 'Mirage',
    archetypes: [
      {
        name: 'Air Patrol',
        colors: ['W', 'U'],
        keyCard: 'Hazerider Drake',
        description: 'Use Femeref Healer to protect your blockers while Hazerider Drake attacks overhead. Keep Tidal Wave ready for a big ground attacker.',
      },
      {
        name: 'Vanishing Fliers',
        colors: ['U', 'B'],
        keyCard: 'Haunting Apparition',
        description: 'Remove key blockers with Dark Banishing. Use Haunting Apparition and Merfolk Raiders to attack while the coast is clear.',
      },
      {
        name: 'Burn and Flanking',
        colors: ['B', 'R'],
        keyCard: "Kaervek's Purge",
        description: "Put the opponent on the defensive with flanking Knights. Kaervek's Purge turns their most expensive blocker into a final burst of damage.",
      },
      {
        name: 'Survive the Twister',
        colors: ['R', 'G'],
        keyCard: 'Savage Twister',
        description: 'Draft sturdy creatures and hold back a threat. Regenerate Jungle Troll before casting Savage Twister.',
      },
      {
        name: 'Life Races',
        colors: ['G', 'W'],
        keyCard: 'Zebra Unicorn',
        description: 'Attack with Zebra Unicorn to gain life, then untap it with Alarum to block. Bring in larger green creatures as the ground fills up.',
      },
    ],
  },
  WTH: {
    setCode: 'WTH',
    setName: 'Weatherlight',
    archetypes: [
      {
        name: 'Air and Ground',
        colors: ['W', 'U'],
        keyCard: 'Cloud Djinn',
        description: 'Hold off ground attacks with Foriysian Brigade while Duskrider Falcon and Cloud Djinn attack overhead.',
      },
      {
        name: 'Graveyard Fuel',
        colors: ['U', 'B'],
        keyCard: 'Buried Alive',
        description: 'Stock the graveyard for Barrow Ghoul with Buried Alive. Send Ophidian through when blockers phase out.',
      },
      {
        name: 'Death Triggers',
        colors: ['B', 'R'],
        keyCard: 'Dingus Staff',
        description: 'Trade creatures with Abyssal Gatekeeper and Bogardan Firefiend. Dingus Staff makes each death hurt its controller.',
      },
      {
        name: 'Land Trades',
        colors: ['R', 'G'],
        keyCard: 'Fallow Wurm',
        description: 'Discard a land to Fallow Wurm and return it with Harvest Wurm. Finish a race with Thunderbolt.',
      },
      {
        name: 'Combat Tricks',
        colors: ['G', 'W'],
        keyCard: 'Familiar Ground',
        description: 'Limit each attacker to one blocker with Familiar Ground. Use Briar Shield and Guided Strike to win those fights.',
      },
    ],
  },
  ICE: {
    setCode: 'ICE',
    setName: 'Ice Age',
    archetypes: [
      {
        name: 'Kjeldoran Skies',
        colors: ['W', 'U'],
        keyCard: 'Wings of Aesthir',
        description: 'Hold the ground with Shield Bearer and Glacial Wall. Give your largest attacker flying with Wings of Aesthir.',
      },
      {
        name: 'Removal and Evasion',
        colors: ['U', 'B'],
        keyCard: 'Essence Vortex',
        description: 'Attack with Abyssal Specter while Dark Banishing and Essence Vortex clear blockers.',
      },
      {
        name: 'Direct Damage',
        colors: ['B', 'R'],
        keyCard: 'Fire Covenant',
        description: 'Trade life for a clear battlefield with Fire Covenant. Finish the game with Soul Burn or Lava Burst.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Giant Trap Door Spider',
        description: 'Use Fyndhorn Elves to get ahead on mana. Keep Giant Trap Door Spider ready to catch an attacker while your Wurms attack.',
      },
      {
        name: 'Bands and Reinforcements',
        colors: ['G', 'W'],
        keyCard: 'Hymn of Rebirth',
        description: 'Block in groups with Kjeldoran Warrior and Woolly Spider. Return the best creature from either graveyard with Hymn of Rebirth.',
      },
    ],
  },
  CSP: {
    setCode: 'CSP',
    setName: 'Coldsnap',
    archetypes: [
      {
        name: 'Frozen Skies',
        colors: ['W', 'U'],
        keyCard: 'Vanish into Memory',
        description: 'Squall Drifter, Boreal Griffin and Frost Raptor attack in the air while Gelid Shackles and Frozen Solid lock down the ground. Vanish into Memory takes a blocker away for a turn and draws cards equal to its power.',
      },
      {
        name: 'Snow Control',
        colors: ['U', 'B'],
        keyCard: 'Blizzard Specter',
        description: 'Chill to the Bone and Rune Snag answer early threats, and Rimewind Taskmage taps down a permanent each turn once you control four snow permanents. Every hit from Blizzard Specter makes your opponent return a permanent to hand or discard a card.',
      },
      {
        name: 'Sacrifice and Recover',
        colors: ['B', 'R'],
        keyCard: 'Deepfire Elemental',
        description: 'Orcish Bloodpainter and Gutless Ghoul turn your creatures into damage and life, and each death lets you pay recover to get back Grim Harvest or Icefall. Later in the game, Deepfire Elemental spends your spare mana on destroying creatures and artifacts.',
      },
      {
        name: 'Aurochs Stampede',
        colors: ['R', 'G'],
        creatureTypes: ['Aurochs'],
        keyCard: 'Wilderness Elemental',
        description: 'Bull Aurochs, Rimehorn Aurochs and Aurochs Herd each grow for every other Aurochs in the attack, and Aurochs Herd finds the next one. Skred and Surging Flame clear blockers, and Wilderness Elemental punishes an opponent who plays nonbasic lands.',
      },
      {
        name: 'Growing Ranks',
        colors: ['G', 'W'],
        keyCard: 'Juniper Order Ranger',
        description: 'Every creature you play after Juniper Order Ranger gets a +1/+1 counter and grows the Ranger as well. Surging Sentinels can bring extra copies along with ripple, and Kjeldoran War Cry wins combat for the whole team.',
      },
      {
        name: 'Returning Martyrs',
        colors: ['W', 'B'],
        keyCard: 'Grim Harvest',
        description: "Sacrifice Martyr of Sands or Martyr of Bones with Grim Harvest in your graveyard, pay its recover cost, and cast it to get the Martyr back. Krovikan Rot and Sun's Bounty return the same way in a slow, grinding deck.",
      },
      {
        name: 'Skred Tempo',
        colors: ['U', 'R'],
        keyCard: 'Skred',
        description: 'With enough snow permanents, Skred kills almost anything for one mana. Surging Flame and Rune Snag improve with every copy you draft, and Frost Raptor and Krovikan Mist win in the air.',
      },
      {
        name: 'Snow Mana',
        colors: ['B', 'G'],
        keyCard: 'Chilling Shade',
        description: 'Boreal Druid and Into the North add to your snow mana. Spend it on pumping Chilling Shade in the air and Boreal Centaur on the ground, and on regenerating Zombie Musher.',
      },
      {
        name: 'Surging Assault',
        colors: ['R', 'W'],
        keyCard: 'Surging Sentinels',
        description: 'Draft several copies of Surging Sentinels, Surging Flame and Kjeldoran War Cry, because each gets better the more of them you play. Goblin Rimerunner stops a blocker every turn to keep the attack going.',
      },
      {
        name: 'Deep Winter',
        colors: ['G', 'U'],
        keyCard: 'Rimewind Taskmage',
        description: 'Boreal Druid and Into the North help you reach the four snow permanents that switch on Rimewind Taskmage and Rimewind Cryomancer. Ronom Serpent holds the ground, and Adarkar Windform finishes the game in the air.',
      },
    ],
  },
  TSP: {
    setCode: 'TSP',
    setName: 'Time Spiral',
    archetypes: [
      {
        name: 'Blink Skies',
        colors: ['W', 'U'],
        keyCard: 'Momentary Blink',
        description: 'Riftwing Cloudskate, Cloudchaser Kestrel and Crookclaw Transmuter do something as they enter and then attack in the air, and Momentary Blink uses each of them again, twice with its blue flashback. Castle Raptors holds the ground while the fliers win the race.',
      },
      {
        name: 'Flash Control',
        colors: ['U', 'B'],
        keyCard: 'Mystical Teachings',
        description: 'Pass the turn with your mana up: Mystical Teachings finds any instant or flash card, from Tendrils of Corruption and Sudden Death to Draining Whelk, and does it again from the graveyard. Looter il-Kor and Careful Consideration keep the answers coming.',
      },
      {
        name: 'Madness',
        colors: ['B', 'R'],
        keyCard: 'Strangling Soot',
        description: 'Trespasser il-Vec, Urborg Syphon-Mage, Flowstone Channeler and Lightning Axe turn discarding into an advantage, casting Dark Withering and Gorgon Recluse for one or two mana. Strangling Soot and its flashback clear the way for the attackers.',
      },
      {
        name: 'Sliver Rush',
        colors: ['R', 'G'],
        creatureTypes: ['Sliver'],
        keyCard: 'Firewake Sliver',
        description: 'Every Sliver shares its ability with the rest: Bonesplitter Sliver and Might Sliver make them all bigger, Two-Headed Sliver makes them hard to block, and Firewake Sliver lets new arrivals attack at once. Gemhide Sliver fixes your mana for Slivers in other colours.',
      },
      {
        name: 'Thallids',
        colors: ['B', 'G'],
        creatureTypes: ['Fungus', 'Saproling'],
        keyCard: 'Deathspore Thallid',
        description: 'Thallid Germinator, Deathspore Thallid and Savage Thallid grow spore counters into Saprolings, and Sporesower Thallid feeds every Fungus at once. Sacrifice the tokens to shrink blockers and grow attackers, or let Thelonite Hermit pump the whole team.',
      },
      {
        name: 'Flanking Knights',
        colors: ['R', 'W'],
        creatureTypes: ['Knight'],
        keyCard: 'Cavalry Master',
        description: 'Benalish Cavalry, Blazing Blade Askari and Knight of the Holy Nimbus shrink whatever blocks them, and Cavalry Master gives them flanking a second time. Rift Bolt and Griffin Guide finish what the early Knights start.',
      },
      {
        name: 'Storm',
        colors: ['U', 'R'],
        keyCard: 'Empty the Warrens',
        description: 'Suspend Rift Bolt and Errant Ephemeron so they arrive on the turn you want, chain cheap spells like Think Twice and Snapback, then copy Empty the Warrens or Grapeshot for each one. Coal Stoker\'s mana makes the big turn bigger.',
      },
    ],
  },
  TMP: {
    setCode: 'TMP',
    setName: 'Tempest',
    archetypes: [
      {
        name: 'Sky Patrol',
        colors: ['W', 'U'],
        keyCard: 'Sky Spirit',
        description: 'Use first strike to hold the ground and race with Sky Spirit and Soltari Trooper. Keep mana open for Capsize.',
      },
      {
        name: 'Shadow and Discard',
        colors: ['U', 'B'],
        keyCard: 'Lobotomy',
        description: 'Attack through blockers with Dauthi Horror and Thalakos Seer. Strip a key answer with Lobotomy before committing another threat.',
      },
      {
        name: 'Sacrifice and Burn',
        colors: ['B', 'R'],
        keyCard: 'Spontaneous Combustion',
        description: 'Trade a small creature for a sweeper with Spontaneous Combustion. Use Kindle or Goblin Bombardment to finish the opponent.',
      },
      {
        name: 'Wurms and Burn',
        colors: ['R', 'G'],
        keyCard: 'Segmented Wurm',
        description: 'Accelerate into Segmented Wurm with Harrow. Clear blockers with burn and save targeted pump spells for other attackers.',
      },
      {
        name: 'First Strike',
        colors: ['G', 'W'],
        keyCard: 'Ranger en-Vec',
        description: 'Force difficult blocks with Ranger en-Vec and Talon Sliver. Buy back Elvish Fury to keep winning combat.',
      },
    ],
  },
  EXO: {
    setCode: 'EXO',
    setName: 'Exodus',
    archetypes: [
      {
        name: 'Flying Patrol',
        colors: ['W', 'U'],
        keyCard: 'Shackles',
        description: 'Keep a ground attacker tapped with Shackles. Send Welkin Hawk and Whiptongue Frog over the defenders.',
      },
      {
        name: 'Shadow and Cards',
        colors: ['U', 'B'],
        keyCard: 'Curiosity',
        description: 'Put Curiosity on a shadow attacker. Use spare cards to fuel Thalakos Drifters or buy back Forbid.',
      },
      {
        name: 'Discard for Damage',
        colors: ['B', 'R'],
        keyCard: 'Ogre Shaman',
        description: 'Play the cards you need before discarding at random to Ogre Shaman. Clear blockers for Carnophage and Dauthi Jackal.',
      },
      {
        name: 'Big Attackers',
        colors: ['R', 'G'],
        keyCard: 'Crashing Boars',
        description: 'Use Wood Elves to reach Crashing Boars. The defender picks a blocker, so save Sonic Burst for a large one.',
      },
      {
        name: 'Counters and Fliers',
        colors: ['G', 'W'],
        keyCard: 'Spike Rogue',
        description: 'Move Spike counters onto Welkin Hawk or Soltari Visionary. Hold Kor Chant for a race.',
      },
      {
        name: 'Shadow Race',
        colors: ['W', 'B'],
        keyCard: 'Dauthi Warlord',
        description: 'Dauthi Warlord grows with every shadow creature. Use Soul Warden to gain time and Slaughter to clear opposing shadow blockers.',
      },
      {
        name: 'Spell Recursion',
        colors: ['U', 'R'],
        keyCard: 'Anarchist',
        description: 'Return Aether Tide with Anarchist to clear the board for a flying attack. Use Scrivener to recover Sonic Burst.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: "Death's Duet",
        description: 'Discard creatures to Vampire Hounds and recover them with Death’s Duet. Wood Elves supplies mana to cast both creatures again.',
      },
      {
        name: 'Fast Reinforcements',
        colors: ['R', 'W'],
        keyCard: 'Pegasus Stampede',
        description: 'Lead with Raging Goblin and cheap white attackers. Trade spare lands for flying tokens with Pegasus Stampede.',
      },
      {
        name: 'Creatures on Demand',
        colors: ['G', 'U'],
        keyCard: 'Merfolk Looter',
        description: 'Use Merfolk Looter to find creatures, then turn extra cards into shadow attacks with Thalakos Drifters. Shift Spike counters onto evasive threats.',
      },
    ],
  },
  STH: {
    setCode: 'STH',
    setName: 'Stronghold',
    archetypes: [
      {
        name: 'Protected Flyers',
        colors: ['W', 'U'],
        keyCard: 'Crystalline Sliver',
        description: 'Hold the ground with Wall of Tears and attack with Cloud Spirit. Use Crystalline Sliver to protect Slivers once your targeted tricks have resolved.',
      },
      {
        name: 'Evasion and Escape',
        colors: ['U', 'B'],
        keyCard: 'Hibernation Sliver',
        description: 'Use Dauthi Trapper to sneak past blockers. Keep life in reserve to return a Sliver in response to removal.',
      },
      {
        name: 'Sacrifice and Burn',
        colors: ['B', 'R'],
        keyCard: 'Acidic Sliver',
        description: 'Make tokens with Lab Rats to feed Stronghold Assassin. Sacrifice blocked Slivers to Acidic Sliver to deal the final points.',
      },
      {
        name: 'Pressure and Pump',
        colors: ['R', 'G'],
        keyCard: 'Spined Sliver',
        description: 'Attack with Spined Sliver and Spike Worker. Move counters after blocks and keep Shock ready for a larger blocker.',
      },
      {
        name: 'Damage Control',
        colors: ['G', 'W'],
        keyCard: 'Victual Sliver',
        description: 'Redirect damage from Warrior en-Kor to Wall of Blossoms. Grow your attackers with Spike counters and cash in a doomed Sliver for life.',
      },
    ],
  },
  ULG: {
    setCode: 'ULG',
    setName: "Urza's Legacy",
    archetypes: [
      {
        name: 'Wings and Wards',
        colors: ['W', 'U'],
        keyCard: 'Sustainer of the Realm',
        description: 'Protect your fliers with Mother of Runes. Hold back Sustainer of the Realm when you need a larger blocker.',
      },
      {
        name: 'Echo Value',
        colors: ['U', 'B'],
        keyCard: 'Raven Familiar',
        description: 'Find a card with Raven Familiar. Sacrifice it to Phyrexian Broodlings before paying echo.',
      },
      {
        name: 'Last Shots',
        colors: ['B', 'R'],
        keyCard: 'Ghitu Slinger',
        description: 'Use Ghitu Slinger and Bone Shredder to clear blockers. Get them back with Unearth for a second pass.',
      },
      {
        name: 'Trampling Rush',
        colors: ['R', 'G'],
        keyCard: 'Rancor',
        description: 'Give Pygmy Pyrosaur trample with Rancor. Pump it after blockers are declared to push damage through.',
      },
      {
        name: 'Land Ambush',
        colors: ['G', 'W'],
        keyCard: 'Treetop Village',
        description: 'Animate Treetop Village before declaring attackers. Hope and Glory can untap it and a second attacker after blocks.',
      },
      {
        name: 'Recurring Sacrifices',
        colors: ['W', 'B'],
        keyCard: 'Phyrexian Reclamation',
        description: 'Gain life with Radiant’s Dragoons and spend it on Phyrexian Reclamation to reuse your echo creatures.',
      },
      {
        name: 'Tap and Untap',
        colors: ['U', 'R'],
        keyCard: 'Goblin Medics',
        description: 'Tap Goblin Medics by attacking. Use Snap to return a blocker and untap two lands for another spell.',
      },
      {
        name: 'Squirrel Supply',
        colors: ['B', 'G'],
        keyCard: 'Deranged Hermit',
        description: 'Feed spare Squirrels to Phyrexian Broodlings. Unearth Yavimaya Granger to find another land.',
      },
      {
        name: 'First Strike',
        colors: ['R', 'W'],
        keyCard: 'Knighthood',
        description: 'Use Knighthood to threaten first strike, then spend spare mana on Ghitu War Cry after blockers are declared.',
      },
      {
        name: 'Open Mana',
        colors: ['G', 'U'],
        keyCard: 'Simian Grunts',
        description: 'Pass with mana for Miscalculation. If your opponent holds back, cast Simian Grunts at the end of their turn.',
      },
    ],
  },
  USG: {
    setCode: 'USG',
    setName: "Urza's Saga",
    archetypes: [
      {
        name: 'Air Patrol',
        colors: ['W', 'U'],
        keyCard: 'Pegasus Charger',
        description: 'Block on the ground with Fog Bank. Send Pegasus Charger and Pendrell Drake over the blockers.',
      },
      {
        name: 'Cycling and Revival',
        colors: ['U', 'B'],
        keyCard: 'Victimize',
        description: 'Cycle Drifting Djinn or Sandbar Serpent early. Sacrifice Ravenous Skirge to Victimize to bring two creatures back.',
      },
      {
        name: 'Goblins for the Ghoul',
        colors: ['B', 'R'],
        keyCard: 'Phyrexian Ghoul',
        description: 'Turn Goblin Offensive tokens into extra damage with Phyrexian Ghoul. Save Arc Lightning for blockers.',
      },
      {
        name: 'Echo Attack',
        colors: ['R', 'G'],
        keyCard: 'Acridian',
        description: 'Cast Acridian early and pay echo before adding another attacker. Use Falter to get past a crowded defense.',
      },
      {
        name: 'Returning Auras',
        colors: ['G', 'W'],
        keyCard: 'Monk Idealist',
        description: 'Put Blanchwood Armor on a flier. Recover it with Monk Idealist if the creature dies.',
      },
      {
        name: 'Pestilence Control',
        colors: ['W', 'B'],
        keyCard: 'Pestilence',
        description: 'Keep Disciple of Grace in play through repeated Pestilence activations. Use Congregate before clearing the board.',
      },
      {
        name: 'Crab and Study',
        colors: ['U', 'R'],
        keyCard: 'Hermetic Study',
        description: 'Enchant Horseshoe Crab with Hermetic Study. Spend blue mana to untap it and finish larger targets with Shower of Sparks.',
      },
      {
        name: 'Graveyard Harvest',
        colors: ['B', 'G'],
        keyCard: 'Fecundity',
        description: 'Sacrifice expendable creatures to Phyrexian Ghoul with Fecundity in play. Rebuild with Victimize.',
      },
      {
        name: 'First Strike',
        colors: ['R', 'W'],
        keyCard: 'Angelic Page',
        description: 'Boost Pegasus Charger with Angelic Page before first strike damage. Use Heat Ray to remove a larger blocker.',
      },
      {
        name: 'Untapped Mana',
        colors: ['G', 'U'],
        keyCard: 'Peregrine Drake',
        description: 'Enchant a land with Fertile Ground. Untap it with Peregrine Drake to cast another spell in the same turn.',
      },
    ],
  },
  ODY: {
    setCode: 'ODY',
    setName: 'Odyssey',
    archetypes: [
      {
        name: 'Birds and tempo',
        colors: ['W', 'U'],
        keyCard: 'Soulcatcher',
        description: 'Fly over ground blockers with Aven Fisher. Tap down opposing fliers with Nomad Decoy, or trade Birds to grow Soulcatcher.',
      },
      {
        name: 'Psychatog control',
        colors: ['U', 'B'],
        keyCard: 'Psychatog',
        description: 'Use Cephalid Looter to find Ghastly Demise and fill your graveyard. Exile pairs of cards to Psychatog when an attack can end the game.',
      },
      {
        name: 'Removal and reach',
        colors: ['B', 'R'],
        keyCard: 'Shower of Coals',
        description: 'Trade creatures early and use Firebolt twice. With seven cards in your graveyard, Shower of Coals deals 4 damage to each of three targets.',
      },
      {
        name: 'Big attacks',
        colors: ['R', 'G'],
        keyCard: 'Crashing Centaur',
        description: 'Attack with Wild Mongrel and Crashing Centaur. Discard Roar of the Wurm for a combat bonus, then cast it from your graveyard.',
      },
      {
        name: 'Squirrel swarm',
        colors: ['G', 'W'],
        keyCard: 'Squirrel Nest',
        description: 'Build up Squirrels with Squirrel Nest. Use Nomad Decoy to open a path for the team or close the game with Overrun.',
      },
      {
        name: 'Sacrifice and recovery',
        colors: ['W', 'B'],
        keyCard: 'Malevolent Awakening',
        description: 'Sacrifice Aven Fisher to Malevolent Awakening to draw a card and recover a creature. Gravedigger can bring the Fisher back.',
      },
      {
        name: 'Spells twice',
        colors: ['U', 'R'],
        keyCard: 'Recoup',
        description: 'Discard Firebolt to Cephalid Looter and cast it with flashback. Save Recoup for a sorcery like Concentrate that has no flashback of its own.',
      },
      {
        name: 'Graveyard value',
        colors: ['B', 'G'],
        keyCard: 'Beast Attack',
        description: 'Sacrifice Diligent Farmhand for a land and a stronger Muscle Burst. Get two threats out of Beast Attack and bring back creatures with Morgue Theft.',
      },
      {
        name: 'First strike and burn',
        colors: ['R', 'W'],
        keyCard: 'Spark Mage',
        description: 'Attack with Patrol Hound and threaten first strike. Clear a blocker with Flame Burst so Spark Mage can hit the player and deal another point to a creature.',
      },
      {
        name: 'Threshold and flashback',
        colors: ['G', 'U'],
        keyCard: 'Roar of the Wurm',
        description: 'Use Careful Study and Cephalid Looter to put Roar of the Wurm into the graveyard. Watch the count before flashing it back so Werebear stays a 4/4.',
      },
    ],
  },
  APC: {
    setCode: 'APC',
    setName: 'Apocalypse',
    archetypes: [
      {
        name: 'Life and Discard',
        colors: ['W', 'B'],
        keyCard: "Gerrard's Verdict",
        description: 'Cast Gerrard’s Verdict early while your opponent still needs lands. Put Soul Link on Putrid Warrior to gain life when it deals damage and again when it takes damage.',
      },
      {
        name: 'Dagger and Fire',
        colors: ['U', 'R'],
        keyCard: 'Minotaur Illusionist',
        description: 'Put Quicksilver Dagger on a spare creature to draw cards while Razorfin Hunter picks off small threats. Give Minotaur Illusionist +2/+0 with Ceta Disciple before sacrificing it to deal 5 damage.',
      },
      {
        name: 'Mana and Muscle',
        colors: ['B', 'G'],
        keyCard: 'Ebony Treefolk',
        description: 'Use Llanowar Dead to cast Penumbra Kavu a turn early. Keep black and green mana open to pump Ebony Treefolk or cast Consume Strength after blocks.',
      },
      {
        name: 'Charging In',
        colors: ['R', 'W'],
        keyCard: 'Flowstone Charger',
        description: 'Attack with Flowstone Charger as a 5/2. Use Manacles of Decay to keep a blocker out of the way or sacrifice Goblin Legionnaire to protect the Charger in combat.',
      },
      {
        name: 'Fliers and Saprolings',
        colors: ['G', 'U'],
        keyCard: 'Aether Mutation',
        description: 'Attack with Gaea’s Skyfolk while Jungle Barrier holds the ground. Return an expensive blocker with Aether Mutation, then cast Strength of Night when your Saprolings attack.',
      },
      {
        name: 'Dega Lifegain',
        colors: ['W', 'B', 'R'],
        keyCard: 'Dega Sanctuary',
        description: 'With Putrid Warrior and Goblin Legionnaire in play, Dega Sanctuary gives you 4 life on your upkeep. Spend 3 of it to regenerate a Degavolver kicked with black mana.',
      },
      {
        name: 'Ceta Card Draw',
        colors: ['U', 'R', 'G'],
        keyCard: 'Ceta Sanctuary',
        description: 'Keep Razorfin Hunter and Gaea’s Skyfolk in play to draw two cards and discard one on your upkeep with Ceta Sanctuary. Look for Jilt to clear two blockers.',
      },
      {
        name: 'Necra Attrition',
        colors: ['B', 'G', 'W'],
        keyCard: 'Necra Sanctuary',
        description: 'Hold the ground with Llanowar Dead and Coalition Honor Guard while Necra Sanctuary takes 3 life from your opponent on your upkeep. Keep white mana open for Necra Disciple to protect a blocker.',
      },
      {
        name: 'Raka Air Force',
        colors: ['R', 'W', 'U'],
        keyCard: 'Raka Sanctuary',
        description: 'Standard Bearer and Coastal Drake let Raka Sanctuary deal 3 damage to a creature on your upkeep. Watch out when the other side is empty, since you must still choose a target.',
      },
      {
        name: 'Ana Assault',
        colors: ['G', 'U', 'B'],
        keyCard: 'Ana Sanctuary',
        description: 'Llanowar Dead supplies black mana and counts as a black permanent. Add Gaea’s Skyfolk and Ana Sanctuary can send a 7/7 flier into combat each turn.',
      },
    ],
  },
  '5DN': {
    setCode: '5DN',
    setName: 'Fifth Dawn',
    archetypes: [
      {
        name: 'Double strike',
        colors: ['W', 'U'],
        keyCard: 'Skyhunter Skirmisher',
        description: 'Give Skyhunter Skirmisher an Opaline Bracers boost twice per combat. Use Into Thin Air to clear an artifact blocker.',
      },
      {
        name: 'Cheap artifacts',
        colors: ['U', 'B'],
        keyCard: 'Qumulox',
        description: 'Search up a one-mana artifact with Trinket Mage. Keep artifacts on the table to grow Nim Grotesque and cast Qumulox early.',
      },
      {
        name: 'Sacrifice for damage',
        colors: ['B', 'R'],
        keyCard: 'Blasting Station',
        description: 'Sacrifice a blocked Dross Crocodile to Blasting Station. Cast another creature to untap the Station and finish off a second blocker.',
      },
      {
        name: 'Clear the blockers',
        colors: ['R', 'G'],
        keyCard: 'Tel-Jilad Justice',
        description: 'Save Tel-Jilad Justice for an artifact blocker. Cast Screaming Fury on Tyrranax when your opponent taps out.',
      },
      {
        name: 'Sunburst attack',
        colors: ['G', 'W'],
        keyCard: 'Fangren Pathcutter',
        description: 'Use Sylvok Explorer and Pentad Prism to grow Suntouched Myr. Attack alongside Fangren Pathcutter to give it trample.',
      },
      {
        name: 'Fight in the air',
        colors: ['W', 'B'],
        keyCard: 'Ebon Drake',
        description: 'Keep Ebon Drake attacking while Loxodon Anchorite protects your blockers. Use Lose Hope to pick off small fliers.',
      },
      {
        name: 'Scry and burn',
        colors: ['U', 'R'],
        keyCard: 'Magma Jet',
        description: 'Use Condescend and Magma Jet to slow down attackers and find more lands. Spend spare red mana on Furnace Whelp.',
      },
      {
        name: 'Count the artifacts',
        colors: ['B', 'G'],
        keyCard: 'Viridian Lorebearers',
        description: 'Build up Nim Grotesque with your own artifacts. Viridian Lorebearers turns opposing artifacts into extra damage.',
      },
      {
        name: 'Move the gear',
        colors: ['R', 'W'],
        keyCard: 'Grafted Wargear',
        description: 'Equip Skyhunter Prowler with Grafted Wargear. Use Armed Response to deal with a large attacker while the Prowler is still on guard.',
      },
      {
        name: 'Five colours',
        colors: ['G', 'U'],
        keyCard: 'Etched Oracle',
        description: 'Enchant a land with Dawn’s Reflection to cast a large Skyreach Manta. Save four counters on Etched Oracle to draw three cards.',
      },
    ],
  },
  DST: {
    setCode: 'DST',
    setName: 'Darksteel',
    archetypes: [
      {
        name: 'Equipment in the air',
        colors: ['W', 'U'],
        keyCard: 'Emissary of Hope',
        description: 'Equip Emissary of Hope with Vulshok Morningstar and race in the air. Tap a blocker with Leonin Bola before attacking.',
      },
      {
        name: 'Evasive pressure',
        colors: ['U', 'B'],
        keyCard: 'Emissary of Despair',
        description: 'Force a repeat draw with Chittering Rats. Keep Emissary of Despair attacking and use Echoing Decay on a flying blocker.',
      },
      {
        name: 'Modular sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Vulshok War Boar',
        description: 'Feed Arcbound Worker to Vulshok War Boar. Move the counter onto Dross Golem so it can hit harder through a narrow defense.',
      },
      {
        name: 'Break through artifacts',
        colors: ['R', 'G'],
        keyCard: 'Oxidize',
        description: 'Open a path for Vulshok War Boar with Oxidize. Save Barbed Lightning for the creatures that Tel-Jilad Outrider cannot slip past.',
      },
      {
        name: 'Protected attackers',
        colors: ['G', 'W'],
        keyCard: 'Stand Together',
        description: 'Equip Auriok Glaivemaster and attack alongside Tel-Jilad Outrider. Spread counters with Stand Together after blocks.',
      },
      {
        name: 'Steal their gear',
        colors: ['W', 'B'],
        keyCard: 'Murderous Spoils',
        description: 'Use Murderous Spoils on an equipped creature, then move the stolen gear onto Grimclaw Bats or Auriok Glaivemaster.',
      },
      {
        name: 'Power out artifacts',
        colors: ['U', 'R'],
        keyCard: 'Fireball',
        description: 'Spend Vedalken Engineer mana on large artifact creatures. Use Krark-Clan Stoker to turn a spare artifact into two more points of Fireball damage.',
      },
      {
        name: 'Hold the ground',
        colors: ['B', 'G'],
        keyCard: 'Infested Roothold',
        description: 'Block artifact creatures with Infested Roothold. Use its Insects to buy time for Grimclaw Bats and Essence Drain.',
      },
      {
        name: 'Equipment rush',
        colors: ['R', 'W'],
        keyCard: 'Test of Faith',
        description: 'Attack early with Auriok Glaivemaster wearing Vulshok Morningstar. Turn a close combat into permanent growth with Test of Faith.',
      },
      {
        name: 'Build a trampler',
        colors: ['G', 'U'],
        keyCard: 'Arcbound Crusher',
        description: 'Cast Arcbound Crusher early with Vedalken Engineer. Follow it with cheap artifacts and keep Echoing Courage ready for combat.',
      },
    ],
  },
  PCY: {
    setCode: 'PCY',
    setName: 'Prophecy',
    archetypes: [
      {
        name: 'Flying Patrol',
        colors: ['W', 'U'],
        keyCard: 'Diving Griffin',
        description: 'Attack with Diving Griffin and leave it up to block. Use Rhystic Deluge to tap a blocker or force the opponent to spend mana.',
      },
      {
        name: 'Hand Pressure',
        colors: ['U', 'B'],
        keyCard: 'Chilling Apparition',
        description: 'Use Rhystic Deluge to tap blockers so Chilling Apparition connects. Once an opponent’s hand is empty, Avatar of Will costs only two blue mana.',
      },
      {
        name: 'Finishing Blows',
        colors: ['B', 'R'],
        keyCard: 'Rhystic Lightning',
        description: 'Keep opposing creatures small with Greel’s Caress and Steal Strength. Save Rhystic Lightning for a bigger target when its controller taps out.',
      },
      {
        name: 'Tapped Out',
        colors: ['R', 'G'],
        keyCard: 'Scoria Cat',
        description: 'Spend your mana before combat to grow Scoria Cat and Spur Grappler. Silt Crawler taps the rest of your lands when it enters.',
      },
      {
        name: 'Protected Growth',
        colors: ['G', 'W'],
        keyCard: 'Troubled Healer',
        description: 'Put counters on small attackers with Thrive. Keep a land to sacrifice to Troubled Healer if a blocker would trade.',
      },
      {
        name: 'Combat Taxes',
        colors: ['W', 'B'],
        keyCard: 'Soul Charmer',
        description: 'Attack with Soul Charmer and Death Charmer when your opponent has little mana left. Steal Strength can swing two blocks at once.',
      },
      {
        name: 'Clear the Way',
        colors: ['U', 'R'],
        keyCard: 'Gulf Squid',
        description: 'Tap opposing lands with Gulf Squid to let Veteran Brawlers attack. Follow up with Rhystic Lightning while the opponent cannot pay.',
      },
      {
        name: 'Graveyard Resources',
        colors: ['B', 'G'],
        keyCard: 'Soul Strings',
        description: 'Trade creatures early to grow an Elephant Resurgence token. Wait for opponents to spend their mana before casting Soul Strings.',
      },
      {
        name: 'Last Land',
        colors: ['R', 'W'],
        keyCard: 'Fault Riders',
        description: 'Attack with Fault Riders and keep Troubled Healer ready. Sacrifice a land for first strike or damage prevention after blockers are declared.',
      },
      {
        name: 'Rhystic Pressure',
        colors: ['G', 'U'],
        keyCard: 'Vintara Elephant',
        description: 'Attack with Vintara Elephant. If your opponent spends three mana to take away trample, cast a Rhystic spell after combat.',
      },
    ],
  },
  NEM: {
    setCode: 'NEM',
    setName: 'Nemesis',
    archetypes: [
      {
        name: 'Flying Rebels',
        colors: ['W', 'U'],
        keyCard: 'Defiant Falcon',
        description: 'Use Defiant Falcon to find Defiant Vanguard. Hold the ground with the Vanguard while Cloudskate attacks overhead.',
      },
      {
        name: 'Fading Fliers',
        colors: ['U', 'B'],
        keyCard: 'Cloudskate',
        description: 'Attack with Cloudskate and clear the air with Seal of Doom. Recast a fading flier after bouncing it with Seal of Removal.',
      },
      {
        name: 'Repeatable Damage',
        colors: ['B', 'R'],
        keyCard: 'Arc Mage',
        description: 'Use Arc Mage and Plague Witch to wear down blockers. Turn excess lands into damage and keep Seal of Doom for bigger threats.',
      },
      {
        name: 'Laccolith Attacks',
        colors: ['R', 'G'],
        keyCard: 'Laccolith Grunt',
        description: 'Attack with Laccolith Grunt and a Seal of Strength in play. Sacrifice the Seal in response to the blocked trigger to take down a larger creature.',
      },
      {
        name: 'Rebel Stampede',
        colors: ['G', 'W'],
        keyCard: 'Stampede Driver',
        description: 'Find Rebels with Defiant Falcon and Defiant Vanguard. Discard a spare card to Stampede Driver to push damage past blockers.',
      },
      {
        name: 'Recruiting Rivals',
        colors: ['W', 'B'],
        keyCard: 'Rathi Intimidator',
        description: 'Use Rathi Intimidator and Defiant Falcon to recruit at the end of the opposing turn. Sacrifice spare recruits to Fanatical Devotion to protect a recruiter.',
      },
      {
        name: 'Open Skies',
        colors: ['U', 'R'],
        keyCard: 'Seal of Fire',
        description: 'Play Seal of Fire early and tap out for Stronghold Zeppelin. Use the Seal or Submerge to clear a blocker.',
      },
      {
        name: 'Fading Sacrifices',
        colors: ['B', 'G'],
        keyCard: 'Blastoderm',
        description: 'Attack with Blastoderm while it has time left. Sacrifice it to Mind Slash before it fades away.',
      },
      {
        name: 'First Strike',
        colors: ['R', 'W'],
        keyCard: 'Lashknife',
        description: 'Give a Laccolith first strike with Lashknife. When blocked, choose between winning combat and dealing damage to a different creature.',
      },
      {
        name: 'Second Wind',
        colors: ['G', 'U'],
        keyCard: 'Seal of Removal',
        description: 'Save Seal of Removal for your own Skyshroud Behemoth or Cloudskate. Return it before the last upkeep trigger resolves and cast it again.',
      },
    ],
  },
  MMQ: {
    setCode: 'MMQ',
    setName: 'Mercadian Masques',
    archetypes: [
      {
        name: 'Flying Rebels',
        colors: ['W', 'U'],
        keyCard: 'Ramosian Sergeant',
        description: 'Use Ramosian Sergeant to recruit a ground force while Rishadan Airship attacks overhead. Keep mana up for Counterspell or a search.',
      },
      {
        name: 'Mercenary Disruption',
        colors: ['U', 'B'],
        keyCard: 'Cateran Kidnappers',
        description: 'Recruit smaller Mercenaries with Cateran Kidnappers. Bounce an expensive blocker with Waterfront Bouncer before attacking.',
      },
      {
        name: 'Repeatable Removal',
        colors: ['B', 'R'],
        keyCard: 'Kris Mage',
        description: 'Pick off small creatures with Kris Mage and save Vendetta for bigger threats. Discard Squee, Goblin Nabob each turn for extra shots.',
      },
      {
        name: 'Fast Giants',
        colors: ['R', 'G'],
        keyCard: 'Hickory Woodlot',
        description: 'Spend Hickory Woodlot counters to cast large creatures early. Clear the last blocker with Thunderclap.',
      },
      {
        name: 'Rebel Reinforcements',
        colors: ['G', 'W'],
        keyCard: 'Ramosian Lieutenant',
        description: 'Fetch Rebels with Ramosian Lieutenant and hold up Invigorate. Spidersilk Armor lets the smaller recruits block fliers.',
      },
      {
        name: 'Rival Recruiters',
        colors: ['W', 'B'],
        keyCard: 'Cateran Brute',
        description: 'Use Cateran Brute and Ramosian Sergeant to find creatures in both colors. Arrest keeps a larger threat out of combat.',
      },
      {
        name: 'Spellshaper Tempo',
        colors: ['U', 'R'],
        keyCard: 'Waterfront Bouncer',
        description: 'Bounce a blocker with Waterfront Bouncer, then attack with Rishadan Airship. Discard spare lands to Kris Mage for damage.',
      },
      {
        name: 'Graveyard Recycling',
        colors: ['B', 'G'],
        keyCard: 'Undertaker',
        description: 'Discard excess lands to Undertaker to replay Highway Robber or Silverglade Elemental. Use their entry abilities to pull ahead.',
      },
      {
        name: 'Wide Attacks',
        colors: ['R', 'W'],
        keyCard: 'Ramosian Rally',
        description: 'Recruit blockers at the end of the opposing turn, then attack in numbers. Tap a fresh creature to cast Ramosian Rally without spending mana.',
      },
      {
        name: 'Spare Lands',
        colors: ['G', 'U'],
        keyCard: 'Silverglade Pathfinder',
        description: 'Trade spare cards for lands with Silverglade Pathfinder, then use the mana for large threats. Keep Waterfront Bouncer ready to break up a double block.',
      },
    ],
  },
  UDS: {
    setCode: 'UDS',
    setName: "Urza's Destiny",
    archetypes: [
      {
        name: 'Enchanted Fliers',
        colors: ['W', 'U'],
        keyCard: 'Fledgling Osprey',
        description: 'Put Capashen Standard on Fledgling Osprey to send it over blockers. Cash in the Aura for a card if the creature is about to die.',
      },
      {
        name: 'Evasive Saboteurs',
        colors: ['U', 'B'],
        keyCard: 'Sigil of Sleep',
        description: 'Enchant Metathran Soldier with Sigil of Sleep to bounce a blocker. Replay Ravenous Rats with Rescue to attack the hand as well.',
      },
      {
        name: 'Sacrifice Outlets',
        colors: ['B', 'R'],
        keyCard: 'Attrition',
        description: 'Feed Goblin Marshal tokens to Attrition. Sacrifice the Marshal before its echo payment to get two more Goblins.',
      },
      {
        name: 'Trample and Burn',
        colors: ['R', 'G'],
        keyCard: 'Scent of Cinder',
        description: 'Clear a blocker with Scent of Cinder before casting more red creatures. Attack with Goliath Beetle and use Ivy Seer to push damage through.',
      },
      {
        name: 'Growing Auras',
        colors: ['G', 'W'],
        keyCard: 'Yavimaya Enchantress',
        description: 'Grow Yavimaya Enchantress with Momentum. Leave mana to sacrifice Capashen Standard if its host faces removal.',
      },
      {
        name: 'Death Triggers',
        colors: ['W', 'B'],
        keyCard: 'Chime of Night',
        description: 'Enchant a disposable creature with Chime of Night, then sacrifice it to Attrition to destroy two nonblack creatures.',
      },
      {
        name: 'Tap and Attack',
        colors: ['U', 'R'],
        keyCard: 'Opposition',
        description: 'Use Goblin Marshal tokens to tap blockers with Opposition. Leave a blue card in hand for Brine Seer.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Yavimaya Elder',
        description: 'Sacrifice Yavimaya Elder for cards and lands. Apprentice Necromancer can bring it back for another trip to the graveyard.',
      },
      {
        name: 'Goblin Assault',
        colors: ['R', 'W'],
        keyCard: 'Trumpet Blast',
        description: 'Build a board with Goblin Marshal. After blocks, cast Trumpet Blast to turn small attackers into serious threats.',
      },
      {
        name: 'Card Advantage',
        colors: ['G', 'U'],
        keyCard: 'Thieving Magpie',
        description: 'Draw extra cards with Thieving Magpie. Use Ivy Seer to turn the green cards you keep into combat tricks.',
      },
    ],
  },
  FUT: {
    setCode: 'FUT',
    setName: 'Future Sight',
    archetypes: [
      {
        name: 'Shadow',
        colors: ['W', 'B'],
        keyCard: 'Cutthroat il-Dal',
        description: 'Augur il-Vec, Spirit en-Dal, Stronghold Rats and a hellbent Cutthroat il-Dal attack with shadow, so almost nothing can block them, while Patrician\'s Scorn and Grave Peril clear the way. A racing deck that chips the opponent out before they can answer.',
      },
      {
        name: 'Hellbent',
        colors: ['B', 'R'],
        keyCard: 'Gathan Raiders',
        description: 'Empty your hand fast: Gathan Raiders grows to a 5/5 with hellbent and unmorphs by discarding a card, Grave Scrabbler and Ichor Slick reward the discard with madness, and Keldon Megaliths and Cutthroat il-Dal switch on once your hand is gone. Henchfiend of Ukor and Bogardan Lancer keep the early pressure up.',
      },
      {
        name: 'Skies',
        colors: ['W', 'U'],
        keyCard: 'Aven Mindcensor',
        description: 'Knight of Sursi, Aven Augur, Whip-Spine Drake, Lucent Liminid and Aven Mindcensor take to the air, while Judge Unworthy, Venser\'s Diffusion and Delay deal with whatever races back. A tempo deck that wins in the air.',
      },
      {
        name: 'Saproling Swarm',
        colors: ['G', 'W'],
        creatureTypes: ['Fungus', 'Saproling'],
        keyCard: 'Sprout Swarm',
        description: 'Sporoloth Ancient and Utopia Mycon grow spore counters into Saprolings and Sprout Swarm convokes a new one every turn with buyback; Kavu Primarch convokes with the swarm, and Marshaling Cry pumps the whole team twice. A go-wide deck that overwhelms blockers.',
      },
      {
        name: 'Storm and Suspend',
        colors: ['U', 'R'],
        keyCard: 'Jhoira of the Ghitu',
        description: 'Suspend Arc Blade, Reality Strobe and Shivan Sand-Mage on quiet turns, then chain spells so Storm Entity arrives big and Haze of Rage copies itself for each spell cast before it. Riddle of Lightning, Foresee and Logic Knot keep the cards and the burn flowing.',
      },
      {
        name: 'Sliver Hive',
        colors: ['R', 'G'],
        creatureTypes: ['Sliver'],
        keyCard: 'Homing Sliver',
        description: 'Homing Sliver gives every Sliver slivercycling to find the rest of the hive, Virulent Sliver poisons with each hit, Frenzy Sliver and Lymph Sliver splash in, and Sliversmith makes Metallic Slivers. A creature deck whose bonuses stack with every Sliver it adds.',
      },
    ],
  },
  PLC: {
    setCode: 'PLC',
    setName: 'Planar Chaos',
    archetypes: [
      {
        name: 'Sliver Beatdown',
        colors: ['R', 'W'],
        creatureTypes: ['Sliver'],
        keyCard: 'Cautery Sliver',
        description: 'Sinew Sliver, Battering Sliver and Reflex Sliver share their bonuses with every Sliver, and Cautery Sliver lets any Sliver be sacrificed for {1} to ping any target. Flanking Riftmarked Knight, Blood Knight and Keldon Marauders keep the pressure on in a fast aggro deck.',
      },
      {
        name: 'Rebels',
        colors: ['W', 'B'],
        creatureTypes: ['Rebel'],
        keyCard: 'Necrotic Sliver',
        description: 'Blightspeaker searches up cheap Rebels, Rathi Trapper and Saltfield Recluse neutralise blockers, and Big Game Hunter, Sunlance and Necrotic Sliver answer whatever gets through. A controlling deck that grinds the opponent down.',
      },
      {
        name: 'Saproling Attrition',
        colors: ['B', 'G'],
        creatureTypes: ['Fungus', 'Saproling'],
        keyCard: 'Darkheart Sliver',
        description: 'Vitaspore and Psychotrope Thallid grow spore counters into Saprolings to sacrifice, Deadly Grub and Deadwood Treefolk leave value behind, and Darkheart Sliver gives Slivers a sacrifice-for-life outlet. A slow deck that trades one-for-one and wins the long game.',
      },
      {
        name: 'Suspend Value',
        colors: ['G', 'U'],
        keyCard: 'Dormant Sliver',
        description: 'Suspended Giant Dustwasp and Veiling Oddity arrive on later turns for two mana, kicked Citanul Woodreaders draws two and a kicked Ana Battlemage strips three cards from a hand, and Harmonize and Dormant Sliver refill your hand. A patient deck that out-cards the opponent.',
      },
      {
        name: 'Time Counters',
        colors: ['U', 'R'],
        keyCard: 'Frenetic Sliver',
        description: 'Vanishing creatures like Lavacore Elemental, Keldon Marauders and Tidewalker hit hard for a few turns, Timecrafting and Timebender add or strip time counters on either side, and Frenetic Sliver dodges removal on a coin flip. A tempo deck that wins before its threats fade.',
      },
    ],
  },
  MOR: {
    setCode: 'MOR',
    setName: 'Morningtide',
    archetypes: [
      {
        name: 'Kithkin Soldiers',
        colors: ['W', 'G'],
        creatureTypes: ['Kithkin', 'Soldier'],
        keyCard: 'Ballyrush Banneret',
        description: "Cheap Kithkin Soldiers come down fast, Ballyrush Banneret makes the next ones cheaper, and reinforce cards like Burrenton Bombardier double as +1/+1 counters from hand. A go-wide aggro deck that Veteran's Armaments rewards for attacking together.",
      },
      {
        name: 'Merfolk Wizards',
        colors: ['W', 'U'],
        creatureTypes: ['Merfolk', 'Wizard'],
        keyCard: 'Stonybrook Banneret',
        description: 'Stonybrook Banneret discounts your Merfolk and Wizards, Sage of Fables grows the Wizards that follow, and kinship creatures reward a deck full of one type. A tempo deck that draws extra cards and wins in the air or on the ground.',
      },
      {
        name: 'Faerie Rogues',
        colors: ['U', 'B'],
        creatureTypes: ['Faerie', 'Rogue'],
        keyCard: 'Notorious Throng',
        description: 'Evasive Faeries and Rogues connect early, then prowl casts Latchkey Faerie, Morsel Theft and Notorious Throng cheaply with their bonus. A tempo deck that rewards dealing combat damage every turn.',
      },
      {
        name: 'Goblin Rogues',
        colors: ['B', 'R'],
        creatureTypes: ['Goblin', 'Rogue'],
        keyCard: 'Frogtosser Banneret',
        description: "Boggart Rogues attack early so prowl turns on: Stinkdrinker Bandit pumps unblocked Rogues, Noggin Whack strips cards and Earwig Squad exiles three cards from the opponent's library. An aggressive deck that punishes every unblocked hit.",
      },
      {
        name: 'Treefolk Shamans',
        colors: ['B', 'G'],
        creatureTypes: ['Treefolk', 'Shaman'],
        keyCard: 'Bosk Banneret',
        description: 'Bosk Banneret ramps into Treefolk and Shamans, whose huge toughness walls up the ground while Everbark Shaman and Fendeep Summoner turn lands and graveyard into value. A slow midrange deck that wins the long game.',
      },
      {
        name: 'Warriors',
        colors: ['R', 'G'],
        creatureTypes: ['Warrior', 'Elf'],
        keyCard: 'Brighthearth Banneret',
        description: 'Bramblewood Paragon gives every Warrior a +1/+1 counter and trample, Brighthearth Banneret makes them cheaper, and Obsidian Battle-Axe hands haste to each new one. A beatdown deck that curves out and tramples through blockers.',
      },
      {
        name: 'Elemental Shamans',
        colors: ['U', 'R'],
        creatureTypes: ['Elemental', 'Shaman'],
        keyCard: 'Rage Forger',
        description: 'Rage Forger grows your Shamans and pings when they attack, Sunflare Shaman turns the Elementals in your graveyard into burn, Lightning Crafter champions a Shaman to ping for 3, and Primal Beyond fixes for Supreme Exemplar at the top. A flexible deck that trades damage for card advantage.',
      },
    ],
  },
  DOM: {
    setCode: 'DOM',
    setName: 'Dominaria',
    archetypes: [
      {
        name: 'Historic Fliers',
        colors: ['W', 'U'],
        keyCard: "Raff Capashen, Ship's Mage",
        description: 'Evasive flying creatures backed by historic synergies. Artifacts, legendaries, and Sagas trigger payoffs while your flyers close the game in the air.',
      },
      {
        name: 'Historic Control',
        colors: ['U', 'B'],
        keyCard: "Chainer's Torment",
        description: 'Grind opponents out with Sagas, removal, and card advantage. Sagas schedule value over three turns while efficient answers keep the board in check.',
      },
      {
        name: 'Reckless Aggro',
        colors: ['B', 'R'],
        keyCard: 'Goblin Chainwhirler',
        description: 'Fast creatures with first strike and haste backed by sacrifice synergies. Tokens serve as expendable resources while you race to close the game.',
      },
      {
        name: 'Kicker Ramp',
        colors: ['R', 'G'],
        keyCard: 'Verix Bladewing',
        description: 'Ramp into large creatures and leverage kicker for late-game flexibility. Cards scale from on-curve plays to devastating threats when you have extra mana.',
      },
      {
        name: 'Saproling Sacrifice',
        colors: ['B', 'G'],
        keyCard: 'Slimefoot, the Stowaway',
        description: 'Generate Saprolings and sacrifice them for value. Thallids and fungus creatures create a self-sustaining engine of tokens and drain effects.',
      },
      {
        name: 'Wizard Spells',
        colors: ['U', 'R'],
        creatureTypes: ['Wizard'],
        keyCard: 'Adeliz, the Cinder Wind',
        description: 'Wizards grow stronger with every instant and sorcery you cast. Build a critical mass of spells and Wizards for explosive prowess-style turns.',
      },
    ],
  },
  KTK: {
    setCode: 'KTK',
    setName: 'Khans of Tarkir',
    archetypes: [
      {
        name: 'Abzan',
        colors: ['W', 'B', 'G'],
        keyCard: 'Anafenza, the Foremost',
        description: 'Outlast your creatures to grow +1/+1 counters, then share keywords like flying and lifelink across your bolstered army. A grindy, resilient midrange strategy.',
      },
      {
        name: 'Jeskai',
        colors: ['U', 'R', 'W'],
        keyCard: 'Narset, Enlightened Master',
        description: 'Cast noncreature spells to trigger prowess, turning every instant and sorcery into a combat trick. Combines card selection, burn, and tempo.',
      },
      {
        name: 'Sultai',
        colors: ['B', 'G', 'U'],
        keyCard: 'Sidisi, Brood Tyrant',
        description: 'Fill your graveyard to fuel powerful delve spells at reduced cost. A midrange-to-control strategy built on exploiting the graveyard as a resource.',
      },
      {
        name: 'Mardu',
        colors: ['R', 'W', 'B'],
        keyCard: 'Butcher of the Horde',
        description: 'Attack each turn to trigger raid bonuses. Wide board presence with tokens and warriors, backed by removal to clear blockers.',
      },
      {
        name: 'Temur',
        colors: ['G', 'U', 'R'],
        keyCard: 'Savage Knuckleblade',
        description: 'Ferocious abilities activate when you control a creature with power 4 or greater. Ramp into the biggest threats in the format.',
      },
    ],
  },
  ALA: {
    setCode: 'ALA',
    setName: 'Shards of Alara',
    archetypes: [
      {
        name: 'Bant Exalted',
        colors: ['G', 'W', 'U'],
        keyCard: 'Rhox War Monk',
        description: 'Exalted creatures like Akrasan Squire, Sigiled Paladin and Rafiq of the Many power up a lone attacker, while Rhox War Monk and Waveskimmer Aven add lifelink and flying to the swing. A midrange deck that attacks with one big creature a turn.',
      },
      {
        name: 'Esper Artifacts',
        colors: ['W', 'U', 'B'],
        keyCard: 'Tower Gargoyle',
        description: 'Artifact creatures like Tower Gargoyle, Sanctum Gargoyle and Esper Battlemage fill the air, Etherium Sculptor makes them cheaper and Master of Etherium grows with each one. A patient deck that wins with fliers.',
      },
      {
        name: 'Grixis Unearth',
        colors: ['U', 'B', 'R'],
        keyCard: 'Blightning',
        description: 'Blightning, Agony Warp and Grixis Charm grind the opponent down while unearth creatures like Dregscape Zombie and Viscera Dragger come back for one more hit. A removal-heavy control deck that wins on card advantage.',
      },
      {
        name: 'Jund Devour',
        colors: ['B', 'R', 'G'],
        keyCard: 'Sprouting Thrinax',
        description: 'Token makers like Sprouting Thrinax and Dragon Fodder feed devour creatures such as Skullmulcher and Predator Dragon, and Jund Charm answers whatever survives. An aggressive midrange deck that turns spare bodies into one big threat.',
      },
      {
        name: 'Naya Big Creatures',
        colors: ['R', 'G', 'W'],
        keyCard: 'Woolly Thoctar',
        description: 'Wild Nacatl and Cylian Elf start fast, then creatures with power 5 or greater like Woolly Thoctar and Rakeclaw Gargantuan switch on Godtoucher and Mosstodon. A stompy deck that wins on the ground.',
      },
    ],
  },
  CON: {
    setCode: 'CON',
    setName: 'Conflux',
    archetypes: [
      {
        name: 'Bant Exalted',
        colors: ['G', 'W', 'U'],
        keyCard: 'Skyward Eye Prophets',
        description: 'Exalted creatures like Rhox Bodyguard, Aven Squire and Giltspire Avenger power up a lone attacker, while Skyward Eye Prophets turns its tap into a land or a card each turn. A midrange deck that attacks with one big creature a turn.',
      },
      {
        name: 'Esper Artifacts',
        colors: ['W', 'U', 'B'],
        keyCard: 'Sludge Strider',
        description: 'Artifact creatures like Esper Cormorants, Vectis Agents and Darklit Gargoyle fill the board while Sludge Strider drains a point each time one comes or goes. A patient deck that wins in the air.',
      },
      {
        name: 'Grixis Control',
        colors: ['U', 'B', 'R'],
        keyCard: 'Elder Mastery',
        description: 'Drag Down, Volcanic Fallout and Banefire clear the board while Elder Mastery strips the opponent\'s hand and Blood Tyrant drains the table. A removal-heavy control deck that wins late.',
      },
      {
        name: 'Jund Sacrifice',
        colors: ['B', 'R', 'G'],
        keyCard: 'Scarland Thrinax',
        description: 'Scarland Thrinax and devour creatures like Hellkite Hatchling eat spare bodies to grow, and Charnelhoard Wurm brings back whatever died. An aggressive midrange deck that trades creatures for counters.',
      },
      {
        name: 'Naya Domain',
        colors: ['R', 'G', 'W'],
        keyCard: 'Knotvine Mystic',
        description: 'Domain cards like Matca Rioters, Wandering Goblins and Exploding Borders grow with every basic land type you control, Knotvine Mystic fixes for them, and Meglonoth punishes every attacker it blocks. A stompy deck that splashes widely and wins on the ground.',
      },
    ],
  },
  SHM: {
    setCode: 'SHM',
    setName: 'Shadowmoor',
    archetypes: [
      {
        name: 'White-Blue Fliers',
        colors: ['W', 'U'],
        keyCard: 'Mistmeadow Witch',
        description: 'Plumeveil and Glamer Spinners flash in as fliers, Puresight Merrow and the untap-symbol creatures turn tapped bodies into value, Mistmeadow Witch blinks blockers out of the way, and Thoughtweft Gambit taps the opposing team for a final swing. A tempo deck that wins in the air.',
      },
      {
        name: 'Blue-Black Evasion',
        colors: ['U', 'B'],
        keyCard: 'Inkfathom Witch',
        description: 'Inkfathom Infiltrator can\'t be blocked, Wasp Lancer flies, and Inkfathom Witch makes every unblocked creature a 4/1, while Merrow Grimeblotter blunts attackers and River\'s Grasp bounces a blocker and strips a card. A slippery deck that chips in damage nothing can block.',
      },
      {
        name: 'Black-Red Wither',
        colors: ['B', 'R'],
        keyCard: 'Spiteflame Witch',
        description: 'Wither creatures like Kulrath Knight leave -1/-1 counters on everything they fight, Murderous Redcap shoots twice thanks to persist, Ashenmoor Gouger hits for four on turn three, and Spiteflame Witch makes each player lose life to close the game. An aggressive removal-heavy deck that wins the counter war.',
      },
      {
        name: 'Red-Green Aggro',
        colors: ['R', 'G'],
        keyCard: 'Tattermunge Witch',
        description: 'Boggart Ram-Gang hastes in with wither, Tattermunge Maniac attacks from turn one, Tattermunge Witch hands blocked attackers trample, and Firespout sweeps the ground or the air depending on the mana you spend. A fast beatdown deck that pushes damage through every block.',
      },
      {
        name: 'Green-White Persist',
        colors: ['G', 'W'],
        keyCard: 'Seedcradle Witch',
        description: 'Kitchen Finks gains life twice, Wilt-Leaf Cavaliers hold the ground, Seedcradle Witch pumps and untaps an attacker, Mercy Killing trades the opponent\'s best creature for a handful of 1/1 Elves, and Reknit regenerates whatever matters. A sturdy midrange deck that trades well and never runs out of bodies.',
      },
    ],
  },
  EVE: {
    setCode: 'EVE',
    setName: 'Eventide',
    archetypes: [
      {
        name: 'White-Black Persist',
        colors: ['W', 'B'],
        keyCard: 'Gwyllion Hedge-Mage',
        description: 'Persist creatures like Restless Apparition come back for a second life, Cauldron Haze hands persist to the whole team, Voracious Hatchling\'s lifelink wins races, and a white-and-black hybrid spell turns Nightsky Mimic into a 4/4 flier. A sticky midrange deck that removal can\'t grind out.',
      },
      {
        name: 'Blue-Red Spells',
        colors: ['U', 'R'],
        keyCard: 'Noggle Hedge-Mage',
        description: 'Blue and red spells shed Shrewd Hatchling\'s counters, a blue-and-red hybrid spell makes Riverfall Mimic an unblockable 3/3, Nucklavee returns your best sorcery and instant, and retrace spells like Flame Jab turn spare lands into burn. A tempo deck that wins on unblockable damage and card flow.',
      },
      {
        name: 'Black-Green Counters',
        colors: ['B', 'G'],
        keyCard: 'Hag Hedge-Mage',
        description: '-1/-1 counters fuel the deck: Noxious Hatchling withers blockers, Canker Abomination enters cheap and big, and Quillspike turns every counter you can remove into +3/+3. A grindy midrange deck that wins the long game on value.',
      },
      {
        name: 'Red-White Aggro',
        colors: ['R', 'W'],
        keyCard: 'Duergar Hedge-Mage',
        description: 'Hearthfire Hobgoblin\'s double strike, Belligerent Hatchling\'s first strike and Battlegate Mimic, a 4/2 first striker after each red-and-white hybrid spell, start fast, Duergar Mine-Captain pumps the attack with the untap symbol, and Moonhold keeps blockers off the table. An aggressive deck that ends games before chroma takes over.',
      },
      {
        name: 'Green-Blue Tempo',
        colors: ['G', 'U'],
        keyCard: 'Selkie Hedge-Mage',
        description: 'Sturdy Hatchling sheds counters with every green or blue spell, Shorecrasher Mimic tramples in as a 5/3 after each green-and-blue hybrid spell, Groundling Pouncer blocks fliers, Wistful Selkie draws a card, and Invert the Skies steals the air for an alpha strike. A midrange deck with the biggest bodies and the best card flow.',
      },
    ],
  },
  ARB: {
    setCode: 'ARB',
    setName: 'Alara Reborn',
    archetypes: [
      {
        name: 'Bant Exalted',
        colors: ['G', 'W', 'U'],
        keyCard: 'Flurry of Wings',
        description: 'Exalted creatures like Ethercaste Knight and Sigiled Behemoth power up a lone attacker, while Enlisted Wurm cascades into a second spell. A midrange deck that attacks with one huge creature a turn.',
      },
      {
        name: 'Esper Artifacts',
        colors: ['W', 'U', 'B'],
        keyCard: 'Etherwrought Page',
        description: 'Evasive artifact creatures and Thopter Foundry\'s fliers hold the skies while Etherwrought Page gains life or drains a little every upkeep and Architects of Will digs for answers. A patient control deck that wins in the air.',
      },
      {
        name: 'Grixis Control',
        colors: ['U', 'B', 'R'],
        keyCard: 'Slave of Bolas',
        description: 'Slave of Bolas, Bituminous Blast and Terminate clear the board while Illusory Demon and Kathari Remnant hold the skies and Drastic Revelation refills the hand. A removal-heavy control deck that wins with fliers.',
      },
      {
        name: 'Jund Cascade',
        colors: ['B', 'R', 'G'],
        keyCard: 'Bloodbraid Elf',
        description: 'Cascade spells like Bloodbraid Elf hand out a free spell, devour creatures like Marrow Chomper eat spare bodies to grow, and Dragon Broodmother makes Dragons that devour too. An aggressive midrange deck that wins on raw card advantage.',
      },
      {
        name: 'Naya Giants',
        colors: ['R', 'G', 'W'],
        keyCard: 'Gloryscale Viashino',
        description: 'Big ground creatures like Valley Rannet and Enlisted Wurm, with Gloryscale Viashino turning every multicolored spell into a bigger attack and Behemoth Sledge adding lifelink and trample. A stompy deck that wins on the ground.',
      },
    ],
  },
  FRF: {
    setCode: 'FRF',
    setName: 'Fate Reforged',
    archetypes: [
      {
        name: 'Abzan Bolster',
        colors: ['W', 'B', 'G'],
        keyCard: 'Daghatar the Adamant',
        description: 'Bolster drops +1/+1 counters on your smallest creature while manifests pad the board with spare bodies. A grindy midrange deck that wins long games one counter at a time.',
      },
      {
        name: 'Jeskai Prowess',
        colors: ['U', 'R', 'W'],
        keyCard: 'Shu Yun, the Silent Tempest',
        description: 'Cheap instants and sorceries trigger prowess on fliers and monks, turning each spell into a combat trick. A tempo deck that chips in through the air and burns out the last points.',
      },
      {
        name: 'Sultai Delve',
        colors: ['B', 'G', 'U'],
        keyCard: 'Tasigur, the Golden Fang',
        description: 'Fill your graveyard, then delve it away to cast big threats and removal for a fraction of their cost. A patient control deck that out-values the opponent late.',
      },
      {
        name: 'Mardu Dash',
        colors: ['R', 'W', 'B'],
        keyCard: 'Alesha, Who Smiles at Death',
        description: 'Dash hasty attackers in and back to hand, swinging every turn while Warriors and removal clear the way. An aggressive deck that keeps sorcery-speed removal from ever catching up.',
      },
      {
        name: 'Temur Ferocious',
        colors: ['G', 'U', 'R'],
        keyCard: 'Yasova Dragonclaw',
        description: 'Land a creature with power 4 or greater to switch on ferocious bonuses, and steal or outsize every blocker. A ramp-and-stomp deck built around the biggest bodies in the format.',
      },
    ],
  },
  DTK: {
    setCode: 'DTK',
    setName: 'Dragons of Tarkir',
    archetypes: [
      {
        name: 'Dromoka Counters',
        colors: ['G', 'W'],
        keyCard: 'Enduring Scalelord',
        description: 'Bolster and megamorph pile +1/+1 counters onto your team, and payoffs grow every time a creature picks one up. A sturdy go-tall midrange deck that wins long combats.',
      },
      {
        name: 'Ojutai Spells',
        colors: ['W', 'U'],
        keyCard: 'Cunning Breezedancer',
        description: 'Fliers and payoffs grow whenever you cast a noncreature spell, with rebound spells coming back for a second use. A tempo deck that pecks from the air and keeps blockers tapped down.',
      },
      {
        name: 'Silumgar Exploit',
        colors: ['U', 'B'],
        keyCard: 'Ruthless Deathfang',
        description: 'Exploit creatures sacrifice themselves or a spare body for removal, card draw and drain. A patient control deck that trades one-for-one and grinds the opponent out.',
      },
      {
        name: 'Kolaghan Dash',
        colors: ['B', 'R'],
        keyCard: 'Swift Warkite',
        description: 'Dash hasty creatures in, swing, and return them to hand before sorcery-speed removal can catch them. An aggressive deck that keeps attacking every turn and finishes with burn.',
      },
      {
        name: 'Atarka Formidable',
        colors: ['R', 'G'],
        keyCard: 'Savage Ventmaw',
        description: "Curve into big creatures and turn on formidable once your team's power reaches 8. A stompy deck that outsizes every blocker and fights its way past the rest.",
      },
    ],
  },
  TDM: {
    setCode: 'TDM',
    setName: 'Tarkir: Dragonstorm',
    archetypes: [
      {
        name: 'Abzan',
        colors: ['W', 'B', 'G'],
        keyCard: 'Felothar, Dawn of the Abzan',
        description: 'Endure pads your board with +1/+1 counters or Spirit tokens. A resilient counters-matter midrange that grows wider and taller every turn and refuses to stay down.',
      },
      {
        name: 'Jeskai',
        colors: ['U', 'R', 'W'],
        keyCard: 'Narset, Jeskai Waymaster',
        description: 'Cast your second spell each turn to trigger flurry, turning a steady stream of cheap instants and sorceries into damage, tokens, and card advantage. A snowballing tempo deck.',
      },
      {
        name: 'Sultai',
        colors: ['B', 'G', 'U'],
        keyCard: 'Kotis, the Fangkeeper',
        description: 'Fill your graveyard, then renew creatures from it to deal out +1/+1 counters and refill your hand. A grindy graveyard-value midrange that wins the long game.',
      },
      {
        name: 'Mardu',
        colors: ['R', 'W', 'B'],
        creatureTypes: ['Warrior'],
        keyCard: "Zurgo, Thunder's Decree",
        description: 'Mobilize creates temporary Warrior tokens every time you attack. Go wide, swing hard, and back the assault with removal to push through the last points of damage.',
      },
      {
        name: 'Temur',
        colors: ['G', 'U', 'R'],
        creatureTypes: ['Dragon'],
        keyCard: 'Eshki Dragonclaw',
        description: "Behold a Dragon to unlock discounts and bonuses, then ramp into the format's biggest fliers. A ferocious ramp-and-Dragons strategy.",
      },
    ],
  },
  BLB: {
    setCode: 'BLB',
    setName: 'Bloomburrow',
    archetypes: [
      {
        name: 'Bats',
        colors: ['W', 'B'],
        creatureTypes: ['Bat'],
        keyCard: 'Zoraline, Cosmos Caller',
        description: 'Use life as a resource — white gains it, black spends it. Bats reward you for both gaining and losing life, letting you flip between aggression and defense as needed.',
      },
      {
        name: 'Otters',
        colors: ['U', 'R'],
        creatureTypes: ['Otter'],
        keyCard: 'Stormsplitter',
        description: 'Cast a high volume of instants and sorceries to trigger Prowess on your Otter creatures. Classic Izzet spell-slinger that gets bigger the more spells you cast.',
      },
      {
        name: 'Frogs',
        colors: ['U', 'G'],
        creatureTypes: ['Frog'],
        keyCard: 'Helga, Skittish Seer',
        description: 'Value engine built around bouncing and blinking Frogs to re-trigger ETB effects. Mana-intensive but generates enormous card advantage in the late game.',
      },
      {
        name: 'Lizards',
        colors: ['B', 'R'],
        creatureTypes: ['Lizard'],
        keyCard: 'Gev, Scaled Scorch',
        description: 'Aggressive deck that rewards dealing damage to opponents and forcing life loss. Creatures gain bonuses when opponents lose life, combining relentless pressure with black removal.',
      },
      {
        name: 'Squirrels',
        colors: ['B', 'G'],
        creatureTypes: ['Squirrel'],
        keyCard: 'Camellia, the Seedmiser',
        description: 'Grindy midrange built around the Forage mechanic — sacrifice Food tokens or exile cards from graveyards for value. Squirrels synergize with food production and graveyard interactions.',
      },
      {
        name: 'Rabbits',
        colors: ['G', 'W'],
        creatureTypes: ['Rabbit'],
        keyCard: 'Finneas, Ace Archer',
        description: 'Flood the board with Rabbit tokens, then use mass pump and anthem effects to swing for lethal all at once. One of the most popular and powerful archetypes in the format.',
      },
      {
        name: 'Birds',
        colors: ['W', 'U'],
        creatureTypes: ['Bird'],
        keyCard: 'Kastral, the Windcrested',
        description: 'Take to the skies with evasive Birds backed by tempo and card selection. Payoffs reward flyers connecting in combat, letting a small aerial force close out games while you hold the ground.',
      },
      {
        name: 'Mice',
        colors: ['R', 'W'],
        creatureTypes: ['Mouse'],
        keyCard: 'Mabel, Heir to Cragflame',
        description: 'Aggressive go-wide Mice that reward attacking with a swarm of small creatures. Valiant triggers fire when you target your own attackers with combat tricks and Equipment, turning cheap creatures into real threats.',
      },
      {
        name: 'Raccoons',
        colors: ['R', 'G'],
        creatureTypes: ['Raccoon'],
        keyCard: 'Muerra, Trash Tactician',
        description: 'Ramp-fueled midrange built on the Expend mechanic — spend mana across a turn to unlock escalating payoffs, then overwhelm the board with oversized Raccoons and big green threats.',
      },
    ],
  },
  ECL: {
    setCode: 'ECL',
    setName: 'Lorwyn Eclipsed',
    archetypes: [
      {
        name: 'Kithkin',
        colors: ['G', 'W'],
        creatureTypes: ['Kithkin'],
        keyCard: "Brigid, Clachan's Heart",
        description: 'Go wide with Kithkin and Kithkin tokens: Thoughtweft Lieutenant and friends pump an attacker every time another Kithkin enters, and behold turns spare Kithkin into cheaper spells. A go-wide creature deck that attacks every turn.',
      },
      {
        name: 'Merfolk',
        colors: ['W', 'U'],
        creatureTypes: ['Merfolk'],
        keyCard: 'Sygg, Wanderwine Wisdom',
        description: 'Merfolk untap each other at end of turn and get stronger when three or more attack, while convoke lets a tapped board pay for spells and bounce buys tempo. A cheap-creature tempo deck that rewards a deep Merfolk count.',
      },
      {
        name: 'Faeries',
        colors: ['U', 'B'],
        creatureTypes: ['Faerie'],
        keyCard: 'Maralen, Fae Ascendant',
        description: 'Play on the opponent\'s turn: flash creatures, counterspells and flying Faerie tokens, with Voracious Tome-Skimmer drawing a card whenever you cast at instant speed. An evasive flash-control deck.',
      },
      {
        name: 'Goblins',
        colors: ['B', 'R'],
        creatureTypes: ['Goblin'],
        keyCard: 'Grub, Storied Matriarch',
        description: 'Flood the board with cheap Goblins and Goblin tokens, then cash them in: Boggart Cursecrafter pings the opponent whenever another Goblin dies, and recursion brings the fallen back. An aggressive sacrifice deck that drains out the last points.',
      },
      {
        name: 'Elementals',
        colors: ['U', 'R'],
        creatureTypes: ['Elemental'],
        keyCard: 'Ashling, Rekindled',
        description: 'Elementals feed each other: Elemental-only mana smooths the curve and Twinflame Travelers doubles their triggers, so a deck dense with them snowballs. A synergy tempo deck that splashes easily.',
      },
      {
        name: 'Elves',
        colors: ['B', 'G'],
        creatureTypes: ['Elf'],
        keyCard: 'High Perfect Morcant',
        description: 'Stock your graveyard with Elf cards to switch on payoffs that gain life, draw and recur, while Morcant\'s Loyalist pumps the team and buys back the fallen. A grindy self-mill midrange deck that out-values the format.',
      },
      {
        name: 'Vivid',
        colors: ['G', 'U'],
        keyCard: 'Glister Bairn',
        description: 'Put as many colours onto your battlefield as you can: vivid cards like Glister Bairn grow with every colour among your permanents, and changelings and fixing make a three- or four-colour board easy. A multicolour midrange deck.',
      },
    ],
  },
  EOE: {
    setCode: 'EOE',
    setName: 'Edge of Eternities',
    archetypes: [
      {
        name: 'Second Spell',
        colors: ['W', 'U'],
        keyCard: 'Space-Time Anomaly',
        description: 'Cast two spells in a single turn to fire off a stream of payoffs. Cheap interaction and artifacts keep the spells flowing while flyers and tokens reward every double-spell turn. A consistent tempo-value deck.',
      },
      {
        name: 'Sacrifice',
        colors: ['W', 'B'],
        keyCard: 'Syr Vondam, Sunstar Exemplar',
        description: 'Field a wide board of efficient creatures and feed them to sacrifice payoffs. Warp lets your threats land early and return later, fueling drain, removal, and relentless pressure.',
      },
      {
        name: 'Spacecraft',
        colors: ['W', 'R'],
        creatureTypes: ['Spacecraft'],
        keyCard: 'Sami, Wildcat Captain',
        description: 'Tap your creatures to station up Spacecraft into enormous artifact threats, then back the assault with aggressive bodies. Go fast on the ground while your ships charge toward liftoff.',
      },
      {
        name: 'Lander Ramp',
        colors: ['U', 'G'],
        keyCard: 'Genemorph Imago',
        description: "Crack Lander tokens for mana and fixing, ramping into the format's biggest threats. The premier two-for-one ramp deck that out-resources the table and splashes bombs.",
      },
      {
        name: 'Void',
        colors: ['B', 'R'],
        keyCard: 'Mutinous Massacre',
        description: 'Sacrifice your own creatures to switch on void payoffs, turning every permanent that dies into value. A grindy sacrifice-aggro deck that controls the board while bleeding the opponent.',
      },
      {
        name: 'Counters',
        colors: ['G', 'W'],
        keyCard: 'Dyadrine, Synthesis Amalgam',
        description: "Take the board early with cheap creatures and pile on +1/+1 counters. Station synergies and counter payoffs build a sticky, go-tall-and-wide deck that's hard to climb back against.",
      },
    ],
  },
  MKM: {
    setCode: 'MKM',
    setName: 'Murders at Karlov Manor',
    archetypes: [
      {
        name: 'Detectives',
        colors: ['W', 'U'],
        creatureTypes: ['Detective'],
        keyCard: 'Private Eye',
        description:
          "Field a squad of Detectives, turn Clues into cards, and ride the format's best evasive bodies. A tempo-value deck that never runs out of gas.",
      },
      {
        name: 'Surveil',
        colors: ['U', 'B'],
        keyCard: 'Curious Cadaver',
        description:
          'Surveil to fix your draws and stock your graveyard, then take over with cheap interaction and recursive threats. A grindy control deck that wins the long game.',
      },
      {
        name: 'Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Rune-Brand Juggler',
        description:
          'Suspect your own creatures to push damage, then sacrifice them for value before the drawback bites. An aggressive deck that turns every body into reach.',
      },
      {
        name: 'Disguise',
        colors: ['R', 'G'],
        keyCard: 'Tin Street Gossip',
        description:
          'Deploy face-down 2/2s early and flip them at the perfect moment for a blowout. A midrange deck that turns every attack into a guessing game.',
      },
      {
        name: 'Face-Down Counters',
        colors: ['G', 'W'],
        keyCard: 'Sumala Sentry',
        description:
          'Cloak and disguise creatures, then cash in the turn-up triggers for +1/+1 counters. A go-tall midrange deck that snowballs off every flip.',
      },
      {
        name: 'Small Creatures',
        colors: ['W', 'B'],
        keyCard: 'Wispdrinker Vampire',
        description:
          'Flood the board with cheap creatures with power 2 or less and drain the opponent with the payoffs that count them. A wide, incremental aggro deck.',
      },
      {
        name: 'Artifacts',
        colors: ['U', 'R'],
        keyCard: 'Gleaming Geardrake',
        description:
          'Investigate for Clues, then sacrifice artifacts to trigger payoffs and refuel. An artifact-fueled tempo deck that converts leftovers into damage.',
      },
      {
        name: 'Graveyard',
        colors: ['B', 'G'],
        keyCard: 'Insidious Roots',
        description:
          'Fill your graveyard and spend it — collect evidence, recur creature cards, and out-attrition the table. A resilient midrange deck with a deep back end.',
      },
      {
        name: 'Go Wide Aggro',
        colors: ['R', 'W'],
        keyCard: 'Meddling Youths',
        description:
          "Attack with three or more creatures every turn to switch on the format's go-wide payoffs. The fastest deck in the format, backed by burn.",
      },
      {
        name: 'Collect Evidence',
        colors: ['G', 'U'],
        keyCard: 'Evidence Examiner',
        description:
          'Bank cards in your graveyard, collect evidence to unlock discounted spells, and grow a threat with +1/+1 counters. A ramp-value deck that plays the biggest spells.',
      },
    ],
  },
  OTJ: {
    setCode: 'OTJ',
    setName: 'Outlaws of Thunder Junction',
    archetypes: [
      {
        name: 'Flash Plot',
        colors: ['W', 'U'],
        keyCard: 'Jem Lightfoote, Sky Explorer',
        description: "Plot cards on your turn, then deploy flash creatures and tricks on the opponent's. A tempo deck that always keeps mana up and threatens free spells from exile.",
      },
      {
        name: 'Crime',
        colors: ['U', 'B'],
        keyCard: 'Tinybones, the Pickpocket',
        description: 'Commit crimes — target opponents and their stuff — to snowball value and disruption. A tempo-control deck that drains the opponent while answering their threats.',
      },
      {
        name: 'Ramp Plot',
        colors: ['U', 'G'],
        keyCard: 'Bonny Pall, Clearcutter',
        description: "Ramp and discount plot cards to set up powerful future turns, then land the format's biggest threats ahead of schedule. A controlling midrange that out-values the table.",
      },
      {
        name: 'Mercenaries',
        colors: ['R', 'W'],
        creatureTypes: ['Mercenary'],
        keyCard: 'Taii Wakeen, Perfect Shot',
        description: 'Go wide with Mercenary tokens and aggressive bodies, then convert the swarm to damage with go-wide payoffs and mass pump. A fast, token-fueled aggro deck.',
      },
      {
        name: 'Outlaws',
        colors: ['B', 'R'],
        keyCard: 'Rakdos, the Muscle',
        description: 'The dedicated outlaw deck — Assassins, Mercenaries, Pirates, Rogues, and Warlocks trigger aggressive payoffs. Apply relentless pressure backed by burn and removal.',
      },
      {
        name: 'Mounts',
        colors: ['G', 'W'],
        creatureTypes: ['Mount'],
        keyCard: 'Miriam, Herd Whisperer',
        description: 'Saddle your Mounts to unlock powerful attack triggers, backed by removal like Throw from the Saddle. The format\'s premier midrange deck, going wide and tall at once.',
      },
    ],
  },
  DSK: {
    setCode: 'DSK',
    setName: 'Duskmourn: House of Horror',
    archetypes: [
      {
        name: 'Eerie Enchantments',
        colors: ['W', 'U'],
        keyCard: 'Overlord of the Mistmoors',
        description: 'Trigger Eerie by playing enchantments and unlocking Rooms. A tempo-value deck that builds an enchantment engine, churning out Glimmer tokens and incremental advantage while flyers close in the air.',
      },
      {
        name: 'Survival',
        colors: ['G', 'W'],
        keyCard: 'Overlord of the Hauntwoods',
        description: 'Keep creatures untapped through your second main phase to switch on Survival payoffs. A go-tall midrange that piles on +1/+1 counters and rewards a sturdy, defensive board.',
      },
      {
        name: 'Manifest Dread',
        colors: ['U', 'G'],
        keyCard: 'Overlord of the Floodpits',
        description: 'Manifest dread to flood the board with face-down 2/2s while stocking your graveyard. A value-midrange that converts card selection into board presence and creatures-entering payoffs.',
      },
      {
        name: 'Delirium',
        colors: ['B', 'G'],
        keyCard: 'Overlord of the Balemurk',
        description: 'Fill your graveyard with four or more card types to unlock Delirium bonuses. A grindy graveyard-value deck that mills, sacrifices, and recurs threats to out-attrition the table.',
      },
      {
        name: 'Sacrifice Aggro',
        colors: ['B', 'R'],
        keyCard: 'Unstoppable Slasher',
        description: 'Throw expendable creatures and tokens at sacrifice outlets for value and reach. An aggressive deck that drains the opponent and turns dying bodies into damage.',
      },
      {
        name: 'Impending',
        colors: ['R', 'G'],
        keyCard: 'Overlord of the Boilerbilges',
        description: "Deploy big threats early with Impending time counters, then ramp into the format's largest creatures. A midrange-ramp deck that overpowers opponents once its haymakers come online.",
      },
    ],
  },
  TMT: {
    setCode: 'TMT',
    setName: 'Teenage Mutant Ninja Turtles',
    archetypes: [
      {
        name: 'Sneak Ninjas',
        colors: ['W', 'B'],
        keyCard: 'Karai, Future of the Foot',
        description: 'Attack with cheap evasive creatures, then sneak a bigger Ninja or spell in for its sneak cost once an attacker goes unblocked; Karai and Karai’s Technique reward every sneak. An aggressive tempo deck that strikes mid-combat.',
      },
      {
        name: 'Robot Army',
        colors: ['U', 'R'],
        keyCard: 'Baxter Stockman',
        description: 'Build a board of Robot tokens and artifact creatures, power them up with Baxter Stockman and bring them back with Brilliance Unleashed, backed by burn. An artifacts tempo deck that pairs removal with evasive machines.',
      },
      {
        name: 'Disappear',
        colors: ['B', 'G'],
        keyCard: 'Pizza Face, Gastromancer',
        description: 'Make your permanents leave the battlefield, by sacrificing Food or trading creatures, to trigger disappear at your end step, while Tainted Treats and other removal keep the board clean. A Food-and-attrition midrange deck.',
      },
      {
        name: 'Alliance Aggro',
        colors: ['R', 'W'],
        keyCard: 'Raph & Leo, Sibling Rivals',
        description: 'Every creature that enters triggers alliance, so cheap creatures and blink effects like Go Ninja Go and The Neutrinos pump the team again and again. The format’s most aggressive deck.',
      },
      {
        name: 'Mutagen Mutants',
        colors: ['G', 'U'],
        keyCard: 'Genghis Frog',
        description: 'Mutants make Mutagen tokens that you sacrifice to put +1/+1 counters on your creatures, while Lessons from Life keeps the land drops coming. A ramp-and-counters midrange deck that wins with big tramplers.',
      },
    ],
  },
  PLS: {
    setCode: 'PLS',
    setName: 'Planeshift',
    archetypes: [
      {
        name: 'Returning Fliers',
        colors: ['W', 'U'],
        keyCard: 'Sawtooth Loon',
        description: 'Return Hunting Drake with Sawtooth Loon and put spare lands on the bottom of your library. Replay the Drake to send a red or green blocker back to the top of its owner’s library.',
      },
      {
        name: 'Empty Hands',
        colors: ['U', 'B'],
        keyCard: 'Marsh Crocodile',
        description: 'Cast Marsh Crocodile as your last card. Let each player discard before you return a creature to your hand, then replay it next turn.',
      },
      {
        name: 'Land Pressure',
        colors: ['B', 'R'],
        keyCard: 'Razing Snidd',
        description: 'Attack with Lava Zombie while Terminate clears blockers. Once you have the lead, cast Razing Snidd to take a land from each player and return a cheap Familiar.',
      },
      {
        name: 'Kavu Assault',
        colors: ['R', 'G'],
        keyCard: 'Sparkcaster',
        description: 'Start with Thornscape Familiar to bring out Sparkcaster early. Later, return Flametongue Kavu with Horned Kavu and replay it to clear another blocker.',
      },
      {
        name: 'Ambush and Rescue',
        colors: ['G', 'W'],
        keyCard: 'Fleetfoot Panther',
        description: 'Flash in Fleetfoot Panther to rescue a creature targeted by removal. Keep green and white mana open for Gerrard’s Command to turn an attacker into a surprise blocker.',
      },
      {
        name: 'Protected Fliers',
        colors: ['W', 'U', 'B'],
        keyCard: "Dromar's Charm",
        description: 'Attack with Silver Drake while Samite Pilgrim protects your creatures. Hold Dromar’s Charm to counter a threat or shrink a blocker.',
      },
      {
        name: 'Bounce and Discard',
        colors: ['U', 'B', 'R'],
        keyCard: "Crosis's Charm",
        description: 'With Warped Devotion in play, return an opposing permanent with Crosis’s Charm to force a discard. Kick Rushing River to do it twice.',
      },
      {
        name: 'Battlemage Recovery',
        colors: ['B', 'R', 'G'],
        keyCard: "Darigaaz's Charm",
        description: 'Trade a kicked Thornscape Battlemage in combat. Use Darigaaz’s Charm to bring it back for a second shot or deal the last three damage directly.',
      },
      {
        name: 'Saproling Reinforcements',
        colors: ['R', 'G', 'W'],
        keyCard: "Rith's Charm",
        description: 'Make three Saprolings with Rith’s Charm before blockers. Sacrifice a survivor to kick Primal Growth and find the colours for both of Thornscape Battlemage’s kickers.',
      },
      {
        name: 'Domain and Draw',
        colors: ['G', 'W', 'U'],
        keyCard: "Treva's Charm",
        description: 'Fetch different basics with Primal Growth to draw more cards with Allied Strategies. Keep Treva’s Charm ready to exile the largest attacker.',
      },
    ],
  },
  INV: {
    setCode: 'INV',
    setName: 'Invasion',
    archetypes: [
      {
        name: 'Bird Tempo',
        colors: ['W', 'U'],
        keyCard: 'Kangee, Aerie Keeper',
        description: 'Take to the skies with evasive fliers and kicker-pumped Birds, riding tempo to victory. A flier-centric deck where kicker turns your lord into a finisher.',
      },
      {
        name: 'Tempo Control',
        colors: ['U', 'B'],
        keyCard: 'Undermine',
        description: 'Counter spells and bounce threats while bleeding the opponent with discard. A tempo-control deck that answers everything and grinds out the long game.',
      },
      {
        name: 'Sacrifice Discard',
        colors: ['B', 'R'],
        keyCard: 'Blazing Specter',
        description: 'Strip the opponent\'s hand with discard and evasive damage, then turn dying creatures into reanimation value. An aggressive disruption deck that attacks resources and life total at once.',
      },
      {
        name: 'Kicker Aggro',
        colors: ['R', 'G'],
        keyCard: 'Fires of Yavimaya',
        description: 'Give your creatures haste and ramp into kicker payoffs, swinging the moment threats hit the board. A fast aggro-ramp deck powered by Kavu and big kicked spells.',
      },
      {
        name: 'Aura Legends',
        colors: ['G', 'W'],
        keyCard: 'Captain Sisay',
        description: 'Suit up a creature with powerful Auras like Armadillo Cloak and tutor up your best legends. A midrange deck that goes tall and grinds out incremental value.',
      },
      {
        name: 'Domain',
        colors: ['W', 'U', 'B', 'R', 'G'],
        keyCard: 'Darigaaz, the Igniter',
        description: "Splash every color to switch on domain and unleash the Coalition Dragons, the format's premier finishers. A greedy five-color goodstuff deck built on mana fixing.",
      },
    ],
  },
  LTR: {
    setCode: 'LTR',
    setName: 'The Lord of the Rings: Tales of Middle-earth',
    archetypes: [
      {
        name: 'Spirits',
        colors: ['W', 'B'],
        keyCard: 'King of the Oathbreakers',
        description: 'Phase your Spirits out of removal and back in to spawn flying tokens. A resilient tempo deck that protects its threats and wins through the air.',
      },
      {
        name: 'Spellslinger',
        colors: ['U', 'R'],
        keyCard: 'Gandalf the Grey',
        description: 'Cast a high volume of instants and sorceries to trigger modal payoffs and recur your spells. A spell-matters tempo-control deck that out-values the table.',
      },
      {
        name: 'Orc Army',
        colors: ['B', 'R'],
        keyCard: 'Mauhúr, Uruk-hai Captain',
        description: 'Amass Orc Army and pump your token horde, where every +1/+1 counter lands amplified. A go-wide aggro deck backed by menace and removal that swarms the board.',
      },
      {
        name: 'Food Sacrifice',
        colors: ['B', 'G'],
        keyCard: 'Shelob, Child of Ungoliant',
        description: 'Turn dying creatures and Spider combat into Food, then sacrifice it for value and reach. A grindy graveyard-and-Food midrange deck that out-attritions the opponent.',
      },
      {
        name: 'Rohirrim Aggro',
        colors: ['R', 'W'],
        keyCard: 'Théoden, King of Rohan',
        description: 'Flood the board with aggressive Humans and grant double strike on entry, then swing for the win. A fast go-wide combat deck built on Rohirrim synergies.',
      },
      {
        name: 'Ring-bearers',
        colors: ['G', 'W'],
        keyCard: 'Frodo Baggins',
        description: 'Lean on legendary creatures and "the Ring tempts you" triggers, growing an evasive Ring-bearer into a game-ender. A midrange deck built on legends and steady Ring value.',
      },
    ],
  },
  SOS: {
    setCode: 'SOS',
    setName: 'Secrets of Strixhaven',
    archetypes: [
      {
        name: 'Silverquill',
        colors: ['W', 'B'],
        keyCard: 'Silverquill, the Disputant',
        description: 'Target creatures with cheap instants and sorceries to trigger repartee, which hands your attackers evasion, +1/+1 counters and card draw, while Silverquill Charm and Social Snub clear the way. A removal-and-tricks tempo deck that wins with small evasive creatures.',
      },
      {
        name: 'Prismari',
        colors: ['U', 'R'],
        keyCard: 'Prismari, the Inspiration',
        description: 'Cast instants and sorceries to trigger opus, pumping creatures like Spectacular Skywhale, with a bigger payoff whenever five or more mana goes into one spell. Burn and card filtering such as Stress Dream keep the board clear. A spells-matter tempo deck that builds towards one big turn.',
      },
      {
        name: 'Witherbloom',
        colors: ['B', 'G'],
        keyCard: 'Witherbloom, the Balancer',
        description: 'Gain a little life every turn with Pests and lifegain creatures to switch on infusion, then grind with recursive creatures, death triggers and cheap removal like Grapple with Death. A lifegain-and-attrition midrange deck that outlasts the opponent.',
      },
      {
        name: 'Lorehold',
        colors: ['R', 'W'],
        keyCard: 'Lorehold, the Historian',
        description: 'Make cards leave your graveyard with flashback and recasting effects like Practiced Scrollsmith, growing Spirit Mascot and discounting Wilt in the Heat along the way. A graveyard-recursion aggro deck that keeps rebuying its best spells.',
      },
      {
        name: 'Quandrix',
        colors: ['G', 'U'],
        keyCard: 'Quandrix, the Proof',
        description: 'Ramp and dig for X spells, then spend lots of mana on one spell to trigger increment and grow your creatures, with Growth Curve doubling their +1/+1 counters. A ramp-and-counters midrange deck that goes bigger than everyone else.',
      },
    ],
  },
  FRA: {
    setCode: 'FRA',
    setName: 'Reality Fracture',
    archetypes: [
      {
        name: 'Fatehold',
        colors: ['W', 'U'],
        keyCard: 'Denzilore Fatehold',
        description: 'Scry and surveil every turn, turning each look at the library into +1/+1 counters, pump and loyalty for your Jace token. A card-selection tempo deck that grows its fliers while it filters its draws.',
      },
      {
        name: 'Konstrari',
        colors: ['R', 'G'],
        keyCard: 'Aerid Konstrari',
        description: 'Make Heartwood tokens to ramp and fix, then cash that mana in for trampling threats and big modal creatures. An artifact-ramp midrange deck that goes over the top.',
      },
      {
        name: 'Stingerquill',
        colors: ['B', 'R'],
        keyCard: 'Ingris Stingerquill',
        description: 'Flood the board with Cadet tokens and hasty attackers, pinging the opponent with every attack and every noncombat burn spell. A go-wide aggro deck that closes with reach.',
      },
      {
        name: 'Theorix',
        colors: ['U', 'B'],
        keyCard: 'Uldaros Theorix',
        description: 'Mill your own library to stock the graveyard, then recast spells with flashback and recursion as threshold payoffs come online. A graveyard-value control deck that out-grinds the opponent.',
      },
      {
        name: 'Vigorbloom',
        colors: ['G', 'W'],
        keyCard: 'Kwia Vigorbloom',
        description: 'Gain life every turn and spread +1/+1 counters across a sturdy board, drawing cards and turning lifegain into value. A counters-and-lifegain midrange deck that outlasts aggression.',
      },
      {
        name: 'Dedicated',
        colors: ['R', 'W'],
        keyCard: 'Mabel, Valley Hero',
        description: 'Curve out with small creatures that pile +1/+1 counters onto whatever just entered, then suit up with Equipment. A counters-matter aggro deck that snowballs early board presence.',
      },
      {
        name: 'Meticulous',
        colors: ['W', 'B'],
        keyCard: 'Edgar, Ancient Bloodlord',
        description: 'Sacrifice creatures and planeswalkers for value, drain life whenever your permanents die, and answer threats with hard removal. An aristocrats midrange deck that trades up.',
      },
      {
        name: 'Innovative',
        colors: ['U', 'R'],
        keyCard: 'Saheeli, Jewel of Avishkar',
        description: 'Cast noncreature spells to make Thopter tokens and trigger prowess, tempoing the opponent with bounce and burn. A spells-matter artifact tempo deck.',
      },
      {
        name: 'Formidable',
        colors: ['B', 'G'],
        keyCard: 'Primal Witchstalker',
        description: 'Mill to fill the graveyard with lands and creatures, then return them to the battlefield while -1/-1 counters and deathtouch handle blockers. A graveyard ramp midrange deck.',
      },
      {
        name: 'Transformative',
        colors: ['G', 'U'],
        keyCard: 'Kiora of Salt and Sand',
        description: 'Ramp with landfall and lean on planeswalkers, empowering Jace and using loyalty abilities to power unblockable attackers. A planeswalker-matters ramp deck.',
      },
    ],
  },
  FIN: {
    setCode: 'FIN',
    setName: 'Final Fantasy',
    archetypes: [
      {
        name: 'Artifacts',
        colors: ['W', 'U'],
        keyCard: 'Cid, Timeless Artificer',
        description: 'Flood the board with artifacts — Equipment, Treasures, and artifact creatures — then cash in go-wide payoffs while card filtering keeps the gas flowing. A tempo-value deck that snowballs as its trinkets pile up.',
      },
      {
        name: 'Sacrifice',
        colors: ['W', 'B'],
        keyCard: 'Judge Magister Gabranth',
        description: "Feed a steady stream of creatures and tokens to sacrifice outlets, wringing two-for-one value and drain out of everything that dies. A grindy attrition deck built on the set's villains.",
      },
      {
        name: 'Equipment Aggro',
        colors: ['W', 'R'],
        keyCard: 'Adelbert Steiner',
        description: "Suit up aggressive creatures with Equipment — much of it attached to a body already — and push damage through with combat keywords like double strike. A fast go-tall aggro deck that's hard to block profitably.",
      },
      {
        name: 'Go-Wide Tokens',
        colors: ['W', 'G'],
        keyCard: 'Rinoa Heartilly',
        description: 'Summons and lower-rarity Eikons flood the board with tokens, then mass pump and anthem effects close the game before attrition sets in. A go-wide aggro deck that ends games early.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: "Jill, Shiva's Dominant",
        description: 'Prolong the game with removal and counters, recurring your spells with flashback before taking over with powerful late-game bombs. A grindy control deck that out-values the table.',
      },
      {
        name: 'Big Spells',
        colors: ['U', 'R'],
        keyCard: 'Tellah, Great Sage',
        description: 'Lean on expensive instants and sorceries, where spending four or more mana on a noncreature spell unlocks extra value. A spell-velocity tempo deck that rewards going big.',
      },
      {
        name: 'Towns Ramp',
        colors: ['U', 'G'],
        keyCard: 'Ignis Scientia',
        description: "Play Towns and other nonbasic lands for repeatable value, ramping into the format's largest threats. A two-for-one ramp deck that out-resources opponents in the late game.",
      },
      {
        name: 'Black Mages',
        colors: ['B', 'R'],
        creatureTypes: ['Wizard'],
        keyCard: 'Black Waltz No. 3',
        description: 'A cheap removal package spits out Wizard tokens that add reach and combat math, recreating the Black Mage dream of slinging elemental damage. An aggressive tempo deck backed by relentless burn.',
      },
      {
        name: 'Graveyard',
        colors: ['B', 'G'],
        keyCard: 'Jenova, Ancient Calamity',
        description: 'Fill your graveyard, then grind the game out with recursion and graveyard payoffs that flip into game-ending threats. A patient value-midrange that simply refuses to stay dead.',
      },
      {
        name: 'Landfall',
        colors: ['R', 'G'],
        keyCard: 'Sazh Katzroy',
        description: 'Trigger landfall every time a land enters, turning even late-game land draws into damage with angry Chocobos and big beaters. A ramp-and-aggro deck that overwhelms with raw board presence.',
      },
    ],
  },
  DFT: {
    setCode: 'DFT',
    setName: 'Aetherdrift',
    archetypes: [
      {
        name: 'Artifact Value',
        colors: ['W', 'U'],
        keyCard: 'Guidelight Pathmaker',
        description: 'Build a broad board of artifact creatures and Vehicles, then turn that artifact density into discounts and repeated value. A patient control deck that eventually overwhelms opponents with its assembled fleet.',
      },
      {
        name: 'Artifact Bleeder',
        colors: ['U', 'B'],
        keyCard: 'Haunted Hellride',
        description: 'Gum up the battlefield with artifact creatures, Toys, and Thopters while artifact payoffs steadily drain the opponent. A controlling attrition deck that wins a life point at a time.',
      },
      {
        name: 'Max Speed Aggro',
        colors: ['B', 'R'],
        keyCard: 'Apocalypse Runner',
        description: "Attack early and keep dealing damage to reach max speed, upgrading efficient attackers into dangerous finishers. The color pair's low curve and direct damage keep the pressure relentless.",
      },
      {
        name: 'Exhaust Midrange',
        colors: ['R', 'G'],
        keyCard: 'Rocketeer Boostbuggy',
        description: 'Use exhaust abilities for one decisive burst of value, with cost reducers helping activate the strongest abilities ahead of schedule. A creature-heavy midrange deck whose racers grow to dominating size.',
      },
      {
        name: 'Vehicles and Mounts Midrange',
        colors: ['G', 'W'],
        keyCard: 'Veteran Beastrider',
        description: 'Balance creatures with Vehicles and Mounts so every ride has someone ready to crew or saddle it. Combat bonuses reinforce the team after attacking, creating a sturdy go-tall midrange deck.',
      },
      {
        name: 'Max Speed Attrition',
        colors: ['W', 'B'],
        keyCard: 'Dune Drifter',
        description: 'Build speed through sacrifice, life drain, and evasive chip damage instead of all-out attacks. Removal and recursive value let this slower max-speed deck clear a path and grind opponents down.',
      },
      {
        name: 'Discard Aggro',
        colors: ['U', 'R'],
        keyCard: 'Boosted Sloop',
        description: 'Cycle and discard cards to trigger aggressive payoffs while continuously improving the quality of your hand. Instant-speed cycling keeps options open before an explosive tempo turn.',
      },
      {
        name: 'Graveyard',
        colors: ['B', 'G'],
        keyCard: 'Thundering Broodwagon',
        description: 'Mill or discard expensive creatures and Vehicles, then reanimate them ahead of schedule. Self-mill and recursion form a five-cylinder value engine that turns the graveyard into a second hand.',
      },
      {
        name: 'Vehicles and Mounts Aggro',
        colors: ['R', 'W'],
        keyCard: 'Cloudspire Skycycle',
        description: "Deploy cheap creatures, Vehicles, and Mounts, then use token generation and combat payoffs to hit fast and hard. This is the format's most dedicated racing deck, built to stay on the attack.",
      },
      {
        name: 'Exhaust Ramp',
        colors: ['G', 'U'],
        keyCard: "Rangers' Aetherhive",
        description: 'Ramp with lands and mana artifacts so you can activate multiple expensive exhaust abilities. Card advantage and oversized finishers reward taking the long route and going over the top.',
      },
    ],
  },
  INR: {
    setCode: 'INR',
    setName: 'Innistrad Remastered',
    archetypes: [
      {
        name: 'Spirits Tempo',
        colors: ['W', 'U'],
        creatureTypes: ['Spirit'],
        keyCard: 'Battleground Geist',
        description: 'Build an evasive Spirit army and protect its clock with bounce, tap effects, and other disruption. Tribal payoffs turn a steady stream of flyers into a fast tempo deck.',
      },
      {
        name: 'Zombies',
        colors: ['U', 'B'],
        creatureTypes: ['Zombie'],
        keyCard: 'Bladestitched Skaab',
        description: 'Trade resources, fill the graveyard, and recur or multiply Zombies for long-game value. Efficient removal and card advantage let the tribe play a controlling midrange game.',
      },
      {
        name: 'Vampires / Madness',
        colors: ['B', 'R'],
        creatureTypes: ['Vampire'],
        keyCard: 'Bloodtithe Harvester',
        description: 'Discard cards for value, cast madness spells at a discount, and use Blood-style rummaging to keep the engine moving. Vampire payoffs add pressure to this aggressive midrange plan.',
      },
      {
        name: 'Werewolves',
        colors: ['R', 'G'],
        creatureTypes: ['Werewolf', 'Wolf'],
        keyCard: 'Howlpack Resurgence',
        description: 'Curve into oversized Werewolves and transform them into dominant attackers. Combat tricks and efficient removal help this stompy deck keep applying pressure.',
      },
      {
        name: 'Humans / Tokens',
        colors: ['G', 'W'],
        creatureTypes: ['Human'],
        keyCard: 'Join the Dance',
        description: 'Develop a wide board of Humans and creature tokens, then grow the team with counters and mass-pump effects. A strong curve lets the deck attack early and scale into the midgame.',
      },
      {
        name: 'Aristocrats',
        colors: ['W', 'B'],
        keyCard: 'Fleshtaker',
        description: 'Create expendable bodies and sacrifice them for cards, removal, and drain effects. Recursive creatures and Spirit tokens make every trade advance a patient attrition plan.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Wandering Mind',
        description: 'Combine cheap instants and sorceries with spells-matter threats, flashback, and token makers. Choose a lean tempo build or a slower control shell, then keep its spell density high.',
      },
      {
        name: 'Morbid / Graveyard',
        colors: ['B', 'G'],
        keyCard: 'Grizzly Ghoul',
        description: 'Enable morbid through combat and sacrifice while stocking the graveyard for recursion and creature-count payoffs. Removal and resilient threats support a grindy midrange game.',
      },
      {
        name: 'Aggro / Tokens',
        colors: ['R', 'W'],
        keyCard: 'Markov Waltzer',
        description: 'Flood the board with efficient creatures and tokens, then force damage through with combat tricks, tap effects, and team-wide bonuses. Prioritize a low curve and sustained pressure.',
      },
      {
        name: 'Self-Mill',
        colors: ['G', 'U'],
        keyCard: 'Vilespawn Spider',
        description: 'Mill creatures and flashback spells into the graveyard, then convert the stocked graveyard into oversized threats and recursive value. Splashing graveyard payoffs can reward careful fixing.',
      },
    ],
  },
  MID: {
    setCode: 'MID',
    setName: 'Innistrad: Midnight Hunt',
    archetypes: [
      {
        name: 'Disturb Spirits',
        colors: ['W', 'U'],
        keyCard: 'Devoted Grafkeeper',
        description: 'Mill yourself early, then cast disturb creatures back from the graveyard as evasive Spirits while tapping down blockers. A tempo deck that gets a second use out of every creature and wins in the air.',
        creatureTypes: ['Spirit'],
      },
      {
        name: 'Decayed Zombies',
        colors: ['U', 'B'],
        keyCard: 'Bladestitched Skaab',
        description: "Fill the board with Zombies and decayed tokens, then pump the horde with Zombie lords and sacrifice what's left for value. A grindy self-mill deck that never runs out of bodies.",
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Vampire Aggro',
        colors: ['B', 'R'],
        keyCard: 'Vampire Socialite',
        description: 'Make the opponent lose life early and grow every Vampire that follows with +1/+1 counters. An aggressive deck that pairs evasive attackers with burn and removal for reach.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Werewolves',
        colors: ['R', 'G'],
        keyCard: 'Kessig Naturalist',
        description: "Flip daybound Werewolves to night and punish opponents who can't cast two spells a turn. A stompy midrange deck whose transformed creatures overpower every blocker.",
        creatureTypes: ['Werewolf'],
      },
      {
        name: 'Coven Humans',
        colors: ['G', 'W'],
        keyCard: 'Dawnhart Wardens',
        description: 'Go wide with Humans and tokens of different sizes to turn on coven bonuses. A go-wide aggro deck that pumps the team each combat and swarms the board.',
        creatureTypes: ['Human'],
      },
      {
        name: 'Sacrifice',
        colors: ['W', 'B'],
        keyCard: 'Fleshtaker',
        description: 'Sacrifice tokens and expendable creatures for life, scry and bigger attackers, then rebuy them with flashback. An attrition deck that comes out ahead of every trade.',
      },
      {
        name: 'Flashback Spells',
        colors: ['U', 'R'],
        keyCard: 'Arcane Infusion',
        description: 'Chain instants and sorceries, then cast them again with flashback to trigger spell payoffs. A spells deck that turns card selection and burn into a steady stream of value.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Grizzly Ghoul',
        description: 'Trade creatures off and reward every death with bigger threats and recursion from the graveyard. A grindy midrange deck that wins the long game on creatures that keep coming back.',
      },
      {
        name: 'Day/Night Aggro',
        colors: ['R', 'W'],
        keyCard: 'Sunrise Cavalier',
        description: 'Curve out with hasty attackers and keep shifting between day and night to grow the team. A fast aggro deck that punishes slow starts before the opponent can stabilize.',
      },
      {
        name: 'Self-Mill Flashback',
        colors: ['G', 'U'],
        keyCard: 'Rootcoil Creeper',
        description: 'Mill your own library to stock flashback cards, then cast them from the graveyard with ramp and mana that only spells from there can use. A value deck that gets stronger the longer the game runs.',
      },
    ],
  },
  STX: {
    setCode: 'STX',
    setName: 'Strixhaven: School of Mages',
    archetypes: [
      {
        name: 'Silverquill',
        colors: ['W', 'B'],
        keyCard: 'Killian, Ink Duelist',
        description: 'Cast cheap instants and sorceries that target your own creatures to trigger magecraft, pumping and protecting evasive fliers and Inklings. A tempo deck that wins in the air while its spells drain and remove.',
      },
      {
        name: 'Prismari',
        colors: ['U', 'R'],
        keyCard: 'Rootha, Mercurial Artist',
        description: 'Fill the deck with instants and sorceries, ramp with Treasure, and cast big spells of five or more mana for Elementals and copies. A spells-matter deck that goes over the top with expensive payoffs.',
      },
      {
        name: 'Witherbloom',
        colors: ['B', 'G'],
        keyCard: 'Dina, Soul Steeper',
        description: 'Make Pests and sacrifice creatures for value, turning every point of life you gain into life your opponent loses. A grindy midrange deck that drains the opponent while staying out of reach.',
      },
      {
        name: 'Lorehold',
        colors: ['R', 'W'],
        keyCard: 'Quintorius, Field Historian',
        description: 'Return and exile cards from your graveyard to make 3/2 Spirits and recast instants and sorceries, pumping a board of Spirits. A graveyard-value aggro deck that keeps attacking with recycled cards.',
        creatureTypes: ['Spirit'],
      },
      {
        name: 'Quandrix',
        colors: ['G', 'U'],
        keyCard: 'Zimone, Quandrix Prodigy',
        description: 'Ramp into X spells and Fractals, then double the +1/+1 counters on your creatures. A counters-ramp deck whose threats scale with every land and every counter.',
      },
    ],
  },
  ELD: {
    setCode: 'ELD',
    setName: 'Throne of Eldraine',
    archetypes: [
      {
        name: 'Artifacts & Enchantments',
        colors: ['W', 'U'],
        keyCard: 'Shinechaser',
        description: 'Fill the board with artifacts and enchantments, from Food and Clues to cheap auras, and reward them with Shinechaser and Arcanist\'s Owl. A flying tempo deck whose creatures outgrow their cost.',
      },
      {
        name: 'Mill Control',
        colors: ['U', 'B'],
        keyCard: 'Drown in the Loch',
        description: 'Mill both libraries to power up Drown in the Loch and graveyard-counting threats, answering everything until the opponent runs out of cards or a big flier closes. A patient control deck.',
      },
      {
        name: 'Sacrifice Knights',
        colors: ['B', 'R'],
        keyCard: 'Steelclaw Lance',
        description: 'Attack with cheap Knights, sacrifice the spent ones and Food for value, and suit up the survivors with Steelclaw Lance. An aggressive deck that turns every trade into reach.',
        creatureTypes: ['Knight'],
      },
      {
        name: 'Non-Humans',
        colors: ['R', 'G'],
        keyCard: 'Grumgully, the Generous',
        description: 'Play only non-Human creatures so Grumgully and friends put extra +1/+1 counters on every one, and trample over the board with Giants and beasts. A stompy midrange deck.',
      },
      {
        name: 'Adventures',
        colors: ['G', 'W'],
        keyCard: 'Wandermare',
        description: 'Cast the Adventure half first and the creature later for two spells from one card, growing Wandermare and Edgewall Innkeeper as you go. A value midrange deck that never runs out of plays.',
      },
      {
        name: 'Knights',
        colors: ['W', 'B'],
        keyCard: 'Wintermoor Commander',
        description: 'Assemble a board of Knights that drain and grow each other, then attack with Wintermoor Commander to make another Knight indestructible. A grindy aggro deck that rewards staying all-Knight.',
        creatureTypes: ['Knight'],
      },
      {
        name: 'Draw Two',
        colors: ['U', 'R'],
        keyCard: 'Improbable Alliance',
        description: 'Draw your second card each turn with cheap cantrips and looters to make Faeries with Improbable Alliance and fuel spells that care about card draw. A tempo deck that flies over the top.',
      },
      {
        name: 'Food',
        colors: ['B', 'G'],
        keyCard: 'Savvy Hunter',
        description: 'Make Food with Bake into a Pie, Giant Opportunity and friends, then eat it for life, cards and payoffs like Savvy Hunter and Tempting Witch. A grindy midrange deck that outlasts the opponent.',
      },
      {
        name: 'Knights Aggro',
        colors: ['R', 'W'],
        keyCard: 'Inspiring Veteran',
        description: 'Curve out with Knights pumped by Inspiring Veteran, and push through with first strike and double strike before the opponent stabilises. A fast aggro deck.',
        creatureTypes: ['Knight'],
      },
      {
        name: 'Ramp',
        colors: ['G', 'U'],
        keyCard: 'Maraleaf Pixie',
        description: 'Ramp with Maraleaf Pixie and mana creatures into big flyers, Hydras and huge X spells, while drawing cards along the way. A ramp deck that goes over the top.',
      },
    ],
  },
  IKO: {
    setCode: 'IKO',
    setName: 'Ikoria: Lair of Behemoths',
    archetypes: [
      {
        name: 'Flying Counters',
        colors: ['W', 'U'],
        keyCard: 'Jubilant Skybonder',
        description: 'Put flying counters on your creatures with Wingspan Mentor, cycling creatures and mutate, then protect the air force by taxing spells aimed at it. A tempo deck that wins in the sky.',
      },
      {
        name: 'Flash',
        colors: ['U', 'B'],
        keyCard: 'Cunning Nightbonder',
        description: 'Hold up mana and cast flash creatures and instants on the opponent\'s turn, ambushing attackers and answering threats at instant speed. A reactive control deck that never taps out on its own turn.',
      },
      {
        name: 'Menace',
        colors: ['B', 'R'],
        keyCard: 'Sonorous Howlbonder',
        description: 'Put menace counters on aggressive creatures and make them so hard to block that chump blocks run out. An aggro deck that punishes a thin board.',
      },
      {
        name: 'Trample',
        colors: ['R', 'G'],
        keyCard: 'Proud Wildbonder',
        description: 'Play the biggest creatures in the set, give them trample counters and stop them being gang-blocked. A stompy midrange deck that pushes damage through any blocker.',
      },
      {
        name: 'Vigilance',
        colors: ['G', 'W'],
        keyCard: 'Alert Heedbonder',
        description: 'Spread vigilance counters, attack with everything and still keep blockers home while gaining life each end step. A midrange deck that grinds out board stalls.',
      },
      {
        name: 'Humans',
        colors: ['W', 'B'],
        creatureTypes: ['Human'],
        keyCard: "General's Enforcer",
        description: 'Go wide with Humans and Human Soldier tokens, then turn them into removal and indestructible threats. A grindy deck that rewards staying all-Human.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Sprite Dragon',
        description: 'Cast cheap instants and sorceries to grow your spell-matter creatures and fill the graveyard for burn that scales with it. A tempo deck that interacts every turn.',
      },
      {
        name: 'Mutate Graveyard',
        colors: ['B', 'G'],
        keyCard: 'Boneyard Lurker',
        description: 'Mill your own library, mutate onto your creatures and bring the best of them back from the graveyard. A grindy value deck that recurs its threats.',
      },
      {
        name: 'Cycling',
        colors: ['R', 'W'],
        keyCard: 'Zenith Flare',
        description: 'Play cards with cycling, reward every cycle with damage, counters and tokens, then finish with a burn spell that counts them. An aggressive deck that never floods.',
      },
      {
        name: 'Mutate',
        colors: ['G', 'U'],
        keyCard: 'Trumpeting Gnarr',
        description: 'Stack mutate creatures on a non-Human, collecting every enters and mutate trigger on one huge threat. A value deck built around a single towering monster.',
      },
    ],
  },
  M19: {
    setCode: 'M19',
    setName: 'Core Set 2019',
    archetypes: [
      {
        name: 'Artifacts',
        colors: ['W', 'U'],
        keyCard: 'Aerial Engineer',
        description: 'Play cheap artifacts so Aerial Engineer and other artifact payoffs switch on, holding the ground with artifact creatures while the payoffs take to the air. A midrange deck that rewards counting artifacts.',
      },
      {
        name: 'Card Advantage Control',
        colors: ['U', 'B'],
        keyCard: 'Psychic Symbiont',
        description: 'Trade with removal and card-advantage creatures like Psychic Symbiont, stripping the opponent\'s hand while refilling yours. A control deck that wins the long game on cards.',
      },
      {
        name: 'Sacrifice Aggro',
        colors: ['B', 'R'],
        keyCard: 'Brawl-Bash Ogre',
        description: 'Turn small creatures and tokens into fuel for Brawl-Bash Ogre and other sacrifice outlets, attacking with menace while removal clears the way. An aggressive deck that cashes in its own creatures.',
      },
      {
        name: 'Dragons',
        colors: ['R', 'G'],
        keyCard: 'Draconic Disciple',
        description: 'Ramp with mana creatures like Draconic Disciple into Dragons and Dragon payoffs like Dragon Egg, closing with big fliers. A ramp deck that goes over the top.',
        creatureTypes: ['Dragon'],
      },
      {
        name: 'Enchantments',
        colors: ['G', 'W'],
        keyCard: 'Satyr Enchanter',
        description: 'Cast Auras and other enchantments to draw cards with Satyr Enchanter and suit up a few sturdy creatures. A midrange deck that grows its threats while keeping a full hand.',
      },
      {
        name: 'Lifegain',
        colors: ['W', 'B'],
        keyCard: 'Regal Bloodlord',
        description: 'Gain life in small bursts so Regal Bloodlord and other lifegain payoffs make Bats and drain the opponent. A grindy deck that stays out of reach while its fliers peck away.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Enigma Drake',
        description: 'Fill the graveyard with instants and sorceries so Enigma Drake hits hard, burning and countering your way past blockers. A tempo deck that leans on cheap spells.',
      },
      {
        name: 'Deathtouch Attrition',
        colors: ['B', 'G'],
        keyCard: 'Poison-Tip Archer',
        description: 'Trade creatures freely and turn every death into lost life with Poison-Tip Archer, holding the board with deathtouch and recursion. A grindy midrange deck that wins the war of attrition.',
      },
      {
        name: 'Go Wide Aggro',
        colors: ['R', 'W'],
        keyCard: 'Heroic Reinforcements',
        description: 'Flood the board with cheap creatures and Soldier tokens, then pump the whole team with Heroic Reinforcements for a hasty alpha strike. A fast aggro deck that ends the game early.',
      },
      {
        name: 'Flying Counters',
        colors: ['G', 'U'],
        keyCard: 'Skyrider Patrol',
        description: 'Grow creatures with +1/+1 counters and grant them flying with Skyrider Patrol, pairing big green bodies with blue evasion. A midrange deck that takes over the skies.',
      },
    ],
  },
  M20: {
    setCode: 'M20',
    setName: 'Core Set 2020',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Empyrean Eagle',
        description: 'Fill the deck with creatures that have flying and pump them all with Empyrean Eagle, holding the ground with sturdy blockers. A tempo deck that races over a stalled board.',
      },
      {
        name: 'Loot Control',
        colors: ['U', 'B'],
        keyCard: 'Tomebound Lich',
        description: 'Trade early with removal and deathtouch, then loot with Tomebound Lich and friends to find the best threats. A control deck that wins the long game on card quality.',
      },
      {
        name: 'Damage Removal',
        colors: ['B', 'R'],
        keyCard: 'Ogre Siegebreaker',
        description: 'Deal damage with burn, pingers and first strikers, then finish wounded creatures with Ogre Siegebreaker. A midrange removal deck that grinds the opponent\'s board away.',
      },
      {
        name: 'Elemental Aggro',
        colors: ['R', 'G'],
        creatureTypes: ['Elemental'],
        keyCard: 'Creeping Trailblazer',
        description: 'Curve out with Elementals that pump each other, led by Creeping Trailblazer, and trample over blockers. A stompy aggro deck that rewards staying on tribe.',
      },
      {
        name: 'Go Wide',
        colors: ['G', 'W'],
        keyCard: 'Ironroot Warlord',
        description: 'Flood the board with creatures and tokens so Ironroot Warlord grows huge and its Soldiers keep coming. A midrange deck that overwhelms single blockers.',
      },
      {
        name: 'Life Drain',
        colors: ['W', 'B'],
        keyCard: 'Corpse Knight',
        description: 'Gain life in small bursts and drain the opponent each time a creature enters, with Corpse Knight and lifegain payoffs. A grindy deck that stays out of reach while chipping away.',
      },
      {
        name: 'Flying Tempo',
        colors: ['U', 'R'],
        keyCard: 'Lightning Stormkin',
        description: 'Attack with hasty fliers like Lightning Stormkin, backed by burn and card draw that keep blockers off the table. An aggressive tempo deck that races in the air.',
      },
      {
        name: 'Creatures Dying',
        colors: ['B', 'G'],
        keyCard: 'Moldervine Reclamation',
        description: 'Trade creatures freely and turn every death into life and cards with Moldervine Reclamation, then recur the best of them. A grindy midrange deck that out-values the opponent.',
      },
      {
        name: 'Air and Ground Aggro',
        colors: ['R', 'W'],
        keyCard: 'Skyknight Vanguard',
        description: 'Curve out with cheap attackers and fliers like Skyknight Vanguard that bring a Soldier token on every attack. A fast aggro deck that ends the game before bombs land.',
      },
      {
        name: 'Elemental Ramp',
        colors: ['G', 'U'],
        creatureTypes: ['Elemental'],
        keyCard: 'Risen Reef',
        description: 'Ramp into big Elementals, each one digging lands onto the battlefield with Risen Reef, and go over the top with card advantage. A value ramp deck that out-sizes the board.',
      },
    ],
  },
  M21: {
    setCode: 'M21',
    setName: 'Core Set 2021',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Watcher of the Spheres',
        description: 'Draft creatures with flying and the cards that make them cheaper or bigger, then race in the air while ground blockers hold the fort. A tempo deck that wins over the top of a stalled board.',
      },
      {
        name: 'Graveyard Value',
        colors: ['U', 'B'],
        keyCard: 'Obsessive Stitcher',
        description: 'Loot and mill your own library to fill the graveyard, then return the best creatures from it. A grindy control deck that trades early and reanimates its threats late.',
      },
      {
        name: 'Sacrifice Aggro',
        colors: ['B', 'R'],
        keyCard: 'Dire Fleet Warmonger',
        description: 'Trade small creatures and fodder for bigger attacks and burn, cashing in creatures before they die for nothing. An aggressive deck that turns every body into damage.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Leafkin Avenger',
        description: 'Ramp into creatures with power 4 or greater and reward having them with extra mana and damage. A stompy midrange deck whose creatures outsize anything across the table.',
      },
      {
        name: '+1/+1 Counters',
        colors: ['G', 'W'],
        keyCard: 'Conclave Mentor',
        description: 'Put +1/+1 counters on your creatures and stack effects that add even more of them. A midrange deck that grows a sturdy board each turn.',
      },
      {
        name: 'Life Gain',
        colors: ['W', 'B'],
        keyCard: 'Indulging Patrician',
        description: 'Gain life in small chunks every turn and turn three or more of it into drain on the opponent. A grindy deck that stays out of reach while its lifelinkers chip away.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Experimental Overload',
        description: 'Fill the deck with instants and sorceries and play creatures that reward casting them, then cash in a graveyard full of spells. A tempo deck that interacts on every turn.',
      },
      {
        name: 'Creatures Dying',
        colors: ['B', 'G'],
        keyCard: 'Twinblade Assassins',
        description: 'Trade creatures freely and draw cards whenever one dies, backed by plenty of removal. A grindy midrange deck that out-values the opponent in long games.',
      },
      {
        name: 'Go-Wide Aggro',
        colors: ['R', 'W'],
        keyCard: 'Alpine Houndmaster',
        description: 'Curve out with cheap creatures, including Dogs that find each other, and reward attacking with several at once. A fast aggro deck that ends the game before the opponent\'s bombs land.',
      },
      {
        name: 'Card Draw',
        colors: ['G', 'U'],
        keyCard: 'Lorescale Coatl',
        description: 'Draw extra cards and play creatures that grow whenever you draw. A value deck that turns card advantage into a bigger board.',
      },
    ],
  },
  ZNR: {
    setCode: 'ZNR',
    setName: 'Zendikar Rising',
    archetypes: [
      {
        name: 'Party Up',
        colors: ['W', 'U'],
        keyCard: 'Spoils of Adventure',
        description: 'Assemble a full party of Cleric, Rogue, Warrior and Wizard, then cash it in for cheap card draw and party-scaled spells. A flexible midrange deck that rewards picking up one creature of each class.',
      },
      {
        name: 'Rogue Mill',
        colors: ['U', 'B'],
        keyCard: 'Soaring Thought-Thief',
        description: 'Mill the opponent with Rogues and spells until eight or more cards sit in their graveyard, switching on bonuses that make the Rogues hit harder. A tempo deck that wins by milling out or by evasive attacks.',
        creatureTypes: ['Rogue'],
      },
      {
        name: 'Party Aggro',
        colors: ['B', 'R'],
        keyCard: 'Ravager\'s Mace',
        description: 'Curve out with a party of Warriors, Rogues and Clerics and push damage through with menace and party-scaled pump. An aggressive deck that turns a diverse board into a fast clock.',
      },
      {
        name: 'Landfall Aggro',
        colors: ['R', 'G'],
        keyCard: 'Brushfire Elemental',
        description: 'Play a land every turn and attack with creatures that grow on landfall, keeping extra lands in hand to time the triggers. A stompy aggro deck whose attackers outsize blockers each time a land enters.',
      },
      {
        name: 'Lands Ramp',
        colors: ['G', 'W'],
        keyCard: 'Murasa Rootgrazer',
        description: 'Put extra lands onto the battlefield and bounce them to replay for repeated landfall triggers. A ramp deck that builds a wide, sturdy board and gains value from every land drop.',
      },
      {
        name: 'Clerics Life Gain',
        colors: ['W', 'B'],
        keyCard: 'Cleric of Life\'s Bond',
        description: 'Build a team of Clerics that gain life whenever another one enters, then turn that life gain into +1/+1 counters. A grindy midrange deck that grows its creatures while staying out of reach.',
        creatureTypes: ['Cleric'],
      },
      {
        name: 'Wizards Spells',
        colors: ['U', 'R'],
        keyCard: 'Umara Mystic',
        description: 'Pair Wizards with cheap instants and sorceries so each spell pumps an attacker. A tempo deck that wins with evasive Wizards backed by interaction.',
        creatureTypes: ['Wizard'],
      },
      {
        name: 'Counters & Kicker',
        colors: ['B', 'G'],
        keyCard: 'Moss-Pit Skeleton',
        description: 'Kick creatures to put +1/+1 counters on them and put recursive threats back on top of your library whenever a counter lands. A grindy midrange deck that keeps redrawing bigger creatures from the graveyard.',
      },
      {
        name: 'Warriors Aggro',
        colors: ['R', 'W'],
        keyCard: 'Kargan Warleader',
        description: 'Flood the board with Warriors that pump each other and equipment that rewards attacking. A fast aggro deck that pressures the opponent from the first turns.',
        creatureTypes: ['Warrior'],
      },
      {
        name: 'Kicker Ramp',
        colors: ['G', 'U'],
        keyCard: 'Lullmage\'s Familiar',
        description: 'Ramp with mana creatures and lands, then cast spells with kicker for their full payoff and gain life on each kicked spell. A value-ramp deck that scales every card into a late-game bomb.',
      },
    ],
  },
  KHM: {
    setCode: 'KHM',
    setName: 'Kaldheim',
    archetypes: [
      {
        name: 'Foretell',
        colors: ['W', 'U'],
        keyCard: 'Vega, the Watcher',
        description: 'Foretell cards on early turns and cast them later for their cheaper cost, drawing a card each time with spells cast from exile. A flying tempo deck that uses its mana on every turn.',
      },
      {
        name: 'Snow Zombies',
        colors: ['U', 'B'],
        keyCard: 'Narfi, Betrayer King',
        description: 'Build a board of snow creatures and Zombies that pump each other, backed by snow lands and recursive threats. A grindy control deck that keeps rebuilding its army from the graveyard.',
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Berserkers',
        colors: ['B', 'R'],
        keyCard: 'Kardur, Doomscourge',
        description: 'Attack relentlessly with Berserkers and boast creatures, and drain the opponent whenever attackers die. An aggressive deck that turns every trade in combat into lost life for the opponent.',
        creatureTypes: ['Berserker'],
      },
      {
        name: 'Big Spells Ramp',
        colors: ['R', 'G'],
        keyCard: 'Svella, Ice Shaper',
        description: 'Ramp with snow mana and Icy Manaliths into large creatures and expensive spells, then cast them for free off the top of the library. A stompy ramp deck that overwhelms the board late.',
      },
      {
        name: 'Go Wide',
        colors: ['G', 'W'],
        keyCard: 'Maja, Bretagard Protector',
        description: 'Flood the board with Human Warrior tokens and small creatures, then pump the whole team with anthems. A go-wide midrange deck that wins by attacking with more creatures than the opponent can block.',
      },
      {
        name: 'Double Spells',
        colors: ['W', 'B'],
        keyCard: 'Firja, Judge of Valor',
        description: 'Cast two spells each turn — cheap creatures, removal and foretold cards — to trigger second-spell payoffs. A lifelinking midrange deck that grinds out card advantage while Angels hold the skies.',
      },
      {
        name: 'Giants & Wizards',
        colors: ['U', 'R'],
        keyCard: 'Aegar, the Freezing Flame',
        description: 'Pair Giants with Wizards and burn spells, dealing excess damage to draw extra cards. A spell-heavy control deck that clears the board and finishes with huge Giants.',
        creatureTypes: ['Giant', 'Wizard'],
      },
      {
        name: 'Elves',
        colors: ['B', 'G'],
        keyCard: 'Harald, King of Skemfar',
        description: 'Assemble an Elf tribe, find more Elves and Warriors off the top, and grow the team with Elf payoffs. A tribal midrange deck that sacrifices and recurs creatures for value.',
        creatureTypes: ['Elf'],
      },
      {
        name: 'Equipment & Auras',
        colors: ['R', 'W'],
        keyCard: 'Koll, the Forgemaster',
        description: 'Suit up creatures with Equipment and Auras, pumping enchanted or equipped tokens and returning fallen nontoken creatures to hand. An aggressive deck that makes every enchanted or equipped creature a threat.',
      },
      {
        name: 'Snow',
        colors: ['G', 'U'],
        keyCard: 'Moritte of the Frost',
        description: 'Play snow lands and snow permanents to power snow costs and payoffs, copying the best permanents along the way. A value midrange deck whose spells get stronger the more snow mana it has.',
      },
    ],
  },
  AFR: {
    setCode: 'AFR',
    setName: 'Adventures in the Forgotten Realms',
    archetypes: [
      {
        name: 'Dungeon Delvers',
        colors: ['W', 'U'],
        keyCard: 'Hama Pashar, Ruin Seeker',
        description: 'Venture into the dungeon again and again while flyers and tappers keep the board in check. A tempo deck that wins on the value of completed dungeons and evasive damage.',
      },
      {
        name: 'Evasive Control',
        colors: ['U', 'B'],
        keyCard: "Krydle of Baldur's Gate",
        description: 'Answer threats with removal and card draw, then slip unblockable or flying attackers past the board. A patient control deck that drains the opponent in small, steady chunks.',
      },
      {
        name: 'Treasure Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Kalain, Reclusive Painter',
        description: 'Make Treasure tokens and cash them in for bigger spells, sacrifice payoffs and creatures that enter larger. An aggressive value deck that turns every leftover token into pressure.',
      },
      {
        name: 'Pack Tactics',
        colors: ['R', 'G'],
        keyCard: 'Targ Nar, Demon-Fang Gnoll',
        description: 'Attack with big creatures and reach 6 total power to switch on pack tactics bonuses every combat. A stompy aggro deck that rewards curving into ever-larger attackers.',
      },
      {
        name: 'Life Gain Counters',
        colors: ['G', 'W'],
        keyCard: 'Trelasarra, Moon Dancer',
        description: 'Gain life in small bursts and grow lifegain payoffs with +1/+1 counters each time you do. A go-wide midrange deck whose team outsizes blockers while the life total keeps it out of reach.',
      },
      {
        name: 'Venture Recursion',
        colors: ['W', 'B'],
        keyCard: 'Barrowin of Clan Undurr',
        description: 'Venture into the dungeon and bring cheap creatures back from the graveyard to keep the board full. A grindy midrange deck that never runs out of bodies.',
      },
      {
        name: 'Dice Rolling',
        colors: ['U', 'R'],
        keyCard: "Farideh, Devil's Chosen",
        description: 'Roll dice with spells and creatures, and cash in the high rolls for cards, damage and evasion. A spell-heavy tempo deck that turns every d20 into extra value.',
      },
      {
        name: 'Death Value',
        colors: ['B', 'G'],
        keyCard: "Shessra, Death's Whisper",
        description: 'Force bad blocks, trade creatures freely and draw cards whenever something dies. A grindy attrition deck that wins the long game on card advantage.',
      },
      {
        name: 'Equipment Aggro',
        colors: ['R', 'W'],
        keyCard: 'Bruenor Battlehammer',
        description: 'Suit up creatures with cheap Equipment and swing hard with the extra power. A fast aggro deck that makes every equipped creature a threat.',
      },
      {
        name: 'Ramp Value',
        colors: ['G', 'U'],
        keyCard: 'Gretchen Titchwillow',
        description: 'Put extra lands onto the battlefield, draw cards and grow into big creatures and expensive spells. A ramp deck that outvalues the opponent once its mana gets going.',
      },
    ],
  },
  VOW: {
    setCode: 'VOW',
    setName: 'Innistrad: Crimson Vow',
    archetypes: [
      {
        name: 'Spirits',
        colors: ['W', 'U'],
        keyCard: 'Brine Comber',
        description: 'Build an evasive army of Spirit tokens and flyers, then bring disturb creatures back as Auras for a second use. A tempo deck that wins in the air while cheap interaction slows the ground.',
        creatureTypes: ['Spirit'],
      },
      {
        name: 'Exploit Zombies',
        colors: ['U', 'B'],
        keyCard: 'Skull Skaab',
        description: 'Exploit expendable creatures and decayed Zombie tokens to set off enters-the-battlefield payoffs. A grindy control deck that wins every trade and keeps refilling the board.',
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Blood Aggro',
        colors: ['B', 'R'],
        keyCard: 'Bloodtithe Harvester',
        description: 'Make Blood tokens and cash them in to filter draws, fuel removal, and power up Vampires. An aggressive deck that turns leftover cards into reach and kills blockers along the way.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Werewolves',
        colors: ['R', 'G'],
        keyCard: 'Child of the Pack',
        description: 'Flip daybound Werewolves to night and fill the board with Wolf tokens. A stompy midrange deck that punishes slow turns and steamrolls opponents once the pack has transformed.',
        creatureTypes: ['Werewolf', 'Wolf'],
      },
      {
        name: 'Training Counters',
        colors: ['G', 'W'],
        keyCard: 'Sigardian Paladin',
        description: 'Train creatures by attacking alongside bigger allies and spread +1/+1 counters across the team. A go-tall midrange deck whose counter payoffs add trample and lifelink.',
      },
      {
        name: 'Vampire Lifegain',
        colors: ['W', 'B'],
        keyCard: 'Markov Purifier',
        description: 'Gain life with lifelink Vampires and drain effects, then turn each life gain into cards and growing threats. A resilient midrange deck that pulls ahead in every exchange.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Spells Control',
        colors: ['U', 'R'],
        keyCard: 'Wandering Mind',
        description: 'Lean on instants and sorceries for removal and card selection while a few evasive threats close the game. A spell-heavy control deck that rewards casting noncreature spells.',
      },
      {
        name: 'Toughness Matters',
        colors: ['B', 'G'],
        keyCard: 'Ancient Lumberknot',
        description: 'Wall up with high-toughness creatures, then let them deal combat damage equal to their toughness. A defensive midrange deck that stalls the ground before turning its blockers into attackers.',
      },
      {
        name: 'Flying Aggro',
        colors: ['R', 'W'],
        keyCard: 'Markov Waltzer',
        description: "Curve out with hasty, evasive creatures and pump the team at the start of each combat. The format's fastest aggro deck, ending the game before its opponents can stabilize.",
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Self-Mill',
        colors: ['G', 'U'],
        keyCard: 'Vilespawn Spider',
        description: 'Mill your own library to stock creature cards and disturb spells, then convert the graveyard into tokens and late-game value. A value deck that gets stronger the longer the game runs.',
      },
    ],
  },
  FDN: {
    setCode: 'FDN',
    setName: 'Foundations',
    archetypes: [
      {
        name: 'Flyers',
        colors: ['W', 'U'],
        keyCard: 'Empyrean Eagle',
        description: "Efficient flying creatures backed by anthem effects and tempo plays. Hold the ground with cheap defenders while an evasive air force races the opponent's clock.",
      },
      {
        name: 'Threshold',
        colors: ['U', 'B'],
        keyCard: 'Dreadwing Scavenger',
        description: 'Fill your graveyard to seven cards to switch on threshold payoffs. A control-tempo deck that trades early, stocks the bin with card selection, and takes over with upgraded threats.',
      },
      {
        name: 'Lifegain',
        colors: ['W', 'B'],
        keyCard: 'Fiendish Panda',
        description: 'Gain life through normal gameplay and convert it into growing threats and drain effects. A resilient midrange deck that pulls ahead in every exchange.',
      },
      {
        name: 'Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Garna, Bloodfist of Keld',
        description: 'Feed expendable creatures and tokens to sacrifice outlets for damage and card advantage. An aggressive attrition deck that turns every death into value.',
      },
      {
        name: 'Power 4+',
        colors: ['R', 'G'],
        keyCard: 'Ruby, Daring Tracker',
        description: 'Ramp into creatures with power four or greater and cash in ferocious payoffs. A stompy midrange deck that wins through raw combat dominance.',
      },
      {
        name: '+1/+1 Counters',
        colors: ['G', 'W'],
        keyCard: 'Good-Fortune Unicorn',
        description: 'Stack +1/+1 counters on your team and reward every counter placed. A go-tall midrange deck whose creatures outgrow anything blocking them.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Balmor, Battlemage Captain',
        description: 'Cast instants and sorceries to trigger prowess-style payoffs and pump your team. A spell-velocity tempo deck that turns cantrips and burn into combat wins.',
      },
      {
        name: 'Morbid',
        colors: ['B', 'G'],
        keyCard: 'Wardens of the Cycle',
        description: 'Make creatures die — yours or theirs — to unlock morbid bonuses and graveyard value. A grindy midrange deck that profits from a full graveyard.',
      },
      {
        name: 'Go-Wide Aggro',
        colors: ['R', 'W'],
        keyCard: 'Heroic Reinforcements',
        description: "Flood the board with cheap creatures and token makers, then push damage through with mass pump and combat tricks. The format's fastest aggro deck.",
      },
      {
        name: 'Ramp Value',
        colors: ['G', 'U'],
        keyCard: 'Tatyova, Benthic Druid',
        description: 'Ramp with extra lands and mana creatures while landfall-style triggers convert each land drop into cards and life. A value-ramp deck that buries opponents in resources.',
      },
    ],
  },
  ONE: {
    setCode: 'ONE',
    setName: 'Phyrexia: All Will Be One',
    archetypes: [
      {
        name: 'Artifact Flyers',
        colors: ['W', 'U'],
        keyCard: 'Cephalopod Sentry',
        description: 'Fill the board with artifacts and artifact creatures, then take to the air with flyers that grow with your artifact count. A tempo deck that wins the race over the top of ground stalls.',
      },
      {
        name: 'Proliferate Toxic',
        colors: ['U', 'B'],
        keyCard: 'Voidwing Hybrid',
        description: 'Land evasive toxic hits, then proliferate to push poison and counters past the finish line. A controlling tempo deck that recurs its threats every time it proliferates.',
      },
      {
        name: 'Oil Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Charforger',
        description: 'Sacrifice creatures and artifacts for value while oil counters pile up on your payoffs. An attrition deck that turns every expendable body into cards and damage.',
      },
      {
        name: 'Oil Aggro',
        colors: ['R', 'G'],
        keyCard: 'Cinderslash Ravager',
        description: 'Put oil counters on your permanents to power up cheaper, bigger threats, then attack early and often. A stompy aggro deck that clears small blockers and keeps the pressure on.',
      },
      {
        name: 'Toxic Aggro',
        colors: ['G', 'W'],
        keyCard: 'Slaughter Singer',
        description: 'Curve out with toxic creatures and pump them on the attack to poison the opponent out fast. A go-wide aggro deck where every connected hit counts double.',
      },
      {
        name: 'Corrupted',
        colors: ['W', 'B'],
        keyCard: 'Vivisection Evangelist',
        description: 'Get the opponent to three poison counters, then unlock corrupted removal and bonuses. A midrange deck that pairs early toxic pressure with powerful payoffs.',
      },
      {
        name: 'Noncreature Spells',
        colors: ['U', 'R'],
        keyCard: 'Serum-Core Chimera',
        description: 'Cast instants, sorceries, and artifacts to charge up oil counters on your payoffs, then cash them in for cards and damage. A spells-matter tempo deck that grinds through blockers.',
      },
      {
        name: 'Toxic Midrange',
        colors: ['B', 'G'],
        keyCard: 'Necrogen Rotpriest',
        description: 'Stack up toxic creatures and threaten deathtouch to make blocking miserable, adding extra poison with every hit. A resilient midrange deck that poisons the opponent out.',
      },
      {
        name: 'Equipment',
        colors: ['R', 'W'],
        keyCard: 'Bladehold War-Whip',
        description: 'Suit up Rebels with Equipment — For Mirrodin! brings its own body — and swing with double strike and cheap equips. An aggressive deck that turns any creature into a must-answer threat.',
        creatureTypes: ['Rebel'],
      },
      {
        name: 'Proliferate',
        colors: ['G', 'U'],
        keyCard: 'Tainted Observer',
        description: 'Spread counters of every kind, then proliferate them — poison, +1/+1, and oil alike. A value midrange deck whose whole board grows with every new creature.',
      },
    ],
  },
  SOM: {
    setCode: 'SOM',
    setName: 'Scars of Mirrodin',
    archetypes: [
      {
        name: 'Metalcraft Flyers',
        colors: ['W', 'U'],
        keyCard: 'Auriok Sunchaser',
        description: 'Turn on metalcraft with cheap artifacts so Auriok Sunchaser flies in as a 3/3, rebuy Myr with Glint Hawk and lock down blockers with Vedalken Certarch. An artifact tempo deck that wins in the air.',
      },
      {
        name: 'Infect Control',
        colors: ['U', 'B'],
        keyCard: 'Plague Stinger',
        description: "Poison the opponent with evasive infect like Plague Stinger, kill blockers with Grasp of Darkness, and add counters with Thrummingbird and Steady Progress's proliferate. A controlling deck that needs ten poison counters, not twenty damage.",
      },
      {
        name: 'Artifact Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Barrage Ogre',
        description: 'Feed spare artifacts to Barrage Ogre and Oxidda Daredevil, while Bleak Coven Vampires drains four once metalcraft is on. An attrition deck that turns expendable artifacts into removal and damage.',
      },
      {
        name: 'Artifact Smash',
        colors: ['R', 'G'],
        keyCard: 'Molder Beast',
        description: "Break the opponent's Equipment with Acid Web Spider and Turn to Slag, and every artifact that goes to the graveyard pumps Molder Beast. A big-bodied midrange deck that punishes metalcraft decks.",
      },
      {
        name: 'Mirran Beatdown',
        colors: ['G', 'W'],
        keyCard: "Ezuri's Brigade",
        description: "Big Mirran bodies that infect can't easily kill, with Ezuri's Brigade trampling over as an 8/8 once metalcraft is on and Untamed Might pushing the last points through. A creature deck that wins the ground war against poison.",
      },
      {
        name: 'Equipment Aggro',
        colors: ['W', 'B'],
        keyCard: 'Sunspear Shikari',
        description: 'Suit up Sunspear Shikari and other cheap attackers with Equipment for first strike and lifelink, while Skinrender and Grasp of Darkness clear the way. A grindy aggro deck that gains back what it spends.',
      },
      {
        name: 'Metalcraft Tempo',
        colors: ['U', 'R'],
        keyCard: 'Embersmith',
        description: 'Cast artifact after artifact so Embersmith pings and Riddlesmith loots, then finish blockers with a metalcraft Galvanic Blast for four. An artifact spells deck that turns every cheap Myr into value.',
      },
      {
        name: 'Infect Aggro',
        colors: ['B', 'G'],
        keyCard: 'Cystbearer',
        description: "Curve out with Cystbearer, Tel-Jilad Fallen and Carrion Call's Insect tokens, then pump an unblocked infecter with Untamed Might. A fast poison deck whose -1/-1 counters double as removal.",
      },
      {
        name: 'Artifact Aggro',
        colors: ['R', 'W'],
        keyCard: 'Auriok Edgewright',
        description: 'Flood the board with cheap artifacts and creatures so Auriok Edgewright gets double strike, then burn blockers with Arc Trail and Galvanic Blast. A fast metalcraft deck that ends games before the Phyrexians set up.',
      },
      {
        name: 'Proliferate',
        colors: ['G', 'U'],
        keyCard: 'Steady Progress',
        description: 'Put poison and -1/-1 counters out with Ichorclaw Myr and green infect creatures, then grow them all with Steady Progress and Thrummingbird. A tempo deck where every proliferate adds poison and cards.',
      },
    ],
  },
  MBS: {
    setCode: 'MBS',
    setName: 'Mirrodin Besieged',
    archetypes: [
      {
        name: 'Metalcraft Flyers',
        colors: ['W', 'U'],
        keyCard: 'Spire Serpent',
        description: 'Fly over with Mirran Spy and Leonin Skyhunter while Spire Serpent walls the ground, then attacks as a 5/7 once you control three artifacts. An artifact tempo deck that wins in the air.',
      },
      {
        name: 'Infect Control',
        colors: ['U', 'B'],
        keyCard: 'Corrupted Conscience',
        description: 'Poison the opponent with Flesh-Eater Imp, steal their best creature with Corrupted Conscience (which gives it infect) and counter answers with Fuel for the Cause, proliferating the poison as you go. A controlling deck that needs ten poison counters, not twenty damage.',
      },
      {
        name: 'Artifact Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Kuldotha Flamefiend',
        description: 'Feed artifacts to Kuldotha Flamefiend and Gnathosaur, with Ichor Wellspring and Mortarpod turning every sacrifice into a card or a ping. An attrition deck that turns expendable artifacts into removal and damage.',
      },
      {
        name: 'Ramp Beatdown',
        colors: ['R', 'G'],
        keyCard: 'Quilled Slagwurm',
        description: 'Trade Viridian Emissary early for an extra land, then land Quilled Slagwurm, Tangle Hulk and Galvanoth before the opponent can answer. A midrange deck that goes bigger than everyone else.',
      },
      {
        name: 'Mirran Midrange',
        colors: ['G', 'W'],
        keyCard: "Melira's Keepers",
        description: "Big Mirran bodies like Kemba's Legion and Melira's Keepers, which infect can't touch, refilled by Lead the Stampede and pushed through with Mirran Mettle. A creature deck that wins the ground war against Phyrexian poison.",
      },
      {
        name: 'Living Weapon',
        colors: ['W', 'B'],
        keyCard: 'Skinwing',
        description: 'Living weapon Equipment such as Flayer Husk and Skinwing arrives with its own Germ, then moves to your other creatures once the Germ dies, while Morbid Plunder rebuys the fallen. A value deck where every Equipment is two threats.',
      },
      {
        name: 'Metalcraft Tempo',
        colors: ['U', 'R'],
        keyCard: 'Concussive Bolt',
        description: 'Fill the board with cheap artifacts to turn on metalcraft, then Concussive Bolt stops every blocker for a lethal swing while Mirran Spy untaps an attacker for every artifact you cast. An artifact aggro deck that ends games in one big turn.',
      },
      {
        name: 'Infect Midrange',
        colors: ['B', 'G'],
        keyCard: 'Septic Rats',
        description: 'Curve out with Septic Rats, Rot Wolf and Blightwidow, and finish off blockers with Virulent Wound, which adds a poison counter when its target dies. A resilient poison deck whose -1/-1 counters double as removal.',
      },
      {
        name: 'Battle Cry Aggro',
        colors: ['R', 'W'],
        keyCard: 'Accorder Paladin',
        description: 'Swarm with Goblin Wardriver, Accorder Paladin and Signal Pest, whose battle cry pumps every other attacker, and give the team first strike with Rally the Forces. A fast go-wide deck that wins before the Phyrexians set up.',
      },
      {
        name: 'Proliferate',
        colors: ['G', 'U'],
        keyCard: 'Plaguemaw Beast',
        description: "Put counters out with Core Prowler's infect hits and Vedalken Infuser's charge counters, then grow them all with Plaguemaw Beast and Fuel for the Cause. A value midrange deck whose every counter keeps growing.",
      },
    ],
  },
  NPH: {
    setCode: 'NPH',
    setName: 'New Phyrexia',
    archetypes: [
      {
        name: 'Splicer Flyers',
        colors: ['W', 'U'],
        keyCard: 'Wing Splicer',
        description: 'Splicers bring 3/3 Golem tokens that share their gifts — flying from Wing Splicer — backed by Spined Thopter and Spire Monitor. A tempo deck that wins in the air while big Golems hold the ground.',
      },
      {
        name: 'Infect Flyers',
        colors: ['U', 'B'],
        keyCard: 'Viral Drake',
        description: 'Poison the opponent with evasive infect creatures like Whispering Specter and Viral Drake, and protect them with bounce and counterspells. A tempo deck that only needs ten poison counters, not twenty damage.',
      },
      {
        name: 'Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Artillerize',
        description: 'Trade creatures and artifacts for value with Artillerize, Ichor Explosion and Furnace Scamp, backed by cheap Phyrexian-mana removal. An attrition deck that turns every expendable body into removal and damage.',
      },
      {
        name: 'Ramp Beatdown',
        colors: ['R', 'G'],
        keyCard: 'Thundering Tanadon',
        description: 'Ramp with Priest of Urabrask and Geosurge into big artifact bodies, then trample over blockers and clear the way with Beast Within and burn. A midrange deck that goes bigger than everyone else.',
      },
      {
        name: 'Splicer Golems',
        colors: ['G', 'W'],
        keyCard: 'Maul Splicer',
        description: 'Splicers flood the board with 3/3 Golem tokens that share trample, vigilance or a +1/+1 boost. A go-big creature deck whose Golems outclass the format\'s commons.',
      },
      {
        name: 'Life Drain',
        colors: ['W', 'B'],
        keyCard: 'Suture Priest',
        description: 'Drain life with Suture Priest, Inquisitor Exarch and War Report while Vault Skirge pays back the Phyrexian mana. A grindy midrange deck that spends life early and gains it all back.',
      },
      {
        name: 'Proliferate Spells',
        colors: ['U', 'R'],
        keyCard: 'Volt Charge',
        description: 'Burn, bounce and draw with Volt Charge, Vapor Snag and Tezzeret\'s Gambit, proliferating counters as you go, and finish with Exarchs. A spells-matter tempo deck that grinds out card advantage.',
      },
      {
        name: 'Infect Midrange',
        colors: ['B', 'G'],
        keyCard: 'Glistener Elf',
        description: 'Curve out with infect creatures, then shrink blockers with Grim Affliction and proliferate the poison toward ten. A resilient poison deck whose -1/-1 counters double as removal.',
      },
      {
        name: 'Phyrexian Aggro',
        colors: ['R', 'W'],
        keyCard: 'Porcelain Legionnaire',
        description: 'Pay life instead of mana for Porcelain Legionnaire and Slash Panther, then make blocks impossible with Ruthless Invasion. A fast aggro deck that ends the game before its life total matters.',
      },
      {
        name: 'Evasive Infect',
        colors: ['G', 'U'],
        keyCard: 'Blighted Agent',
        description: 'Sneak unblockable infect creatures through and pump them with Mutagenic Growth and Triumph of the Hordes. A combo-aggro deck that can win from one connected hit.',
      },
    ],
  },
  CNS: {
    setCode: 'CNS',
    setName: 'Conspiracy',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Sky Spirit',
        description: 'Hold the ground with defenders while Sky Spirit attacks. Favorable Winds makes every token from Rousing of Souls a bigger threat.',
      },
      {
        name: 'Reanimation',
        colors: ['U', 'B'],
        keyCard: 'Extract from Darkness',
        description: 'Cycle a Shoreline Ranger or Twisted Abomination to find a land. Bring back the best creature in any graveyard with Extract from Darkness.',
      },
      {
        name: 'Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Spontaneous Combustion',
        description: 'Sacrifice Pitchburn Devils to Spontaneous Combustion. Put the extra damage on a creature big enough to survive the sweep.',
      },
      {
        name: 'Hasty finishers',
        colors: ['R', 'G'],
        keyCard: 'Fires of Yavimaya',
        description: 'Use Sakura-Tribe Elder to reach your expensive creatures. With Fires of Yavimaya, even a late Pelakka Wurm can attack right away.',
      },
      {
        name: 'Parley tokens',
        colors: ['G', 'W'],
        keyCard: 'Woodvine Elemental',
        description: 'Build a crowd with Rousing of Souls and Selvala’s Charge. Attack alongside Woodvine Elemental to turn every nonland revealed into a bonus for the whole team.',
      },
      {
        name: 'Council votes',
        colors: ['W', 'B'],
        keyCard: 'Mortify',
        description: 'Brago’s Representative gives you another vote and Grudge Keeper punishes opponents who disagree. Keep Mortify for the threat the table leaves alive.',
      },
      {
        name: 'Dethrone',
        colors: ['U', 'R'],
        keyCard: 'Marchesa\'s Smuggler',
        description: 'Attack the player with the most life to grow your creatures. Marchesa’s Smuggler gets Marchesa’s Infiltrator past blockers for an extra card.',
      },
      {
        name: 'Morbid',
        colors: ['B', 'G'],
        keyCard: 'Deathreap Ritual',
        description: 'Save Plagued Rusalka for a turn when nothing else dies. Deathreap Ritual rewards you at every end step, including your opponents’ turns.',
      },
      {
        name: 'Defenders',
        colors: ['R', 'W'],
        keyCard: 'Flamewright',
        description: 'Make Construct tokens with Flamewright and count them for Vent Sentinel. Sacrifice a defender after blocks to finish off a damaged creature.',
      },
      {
        name: 'Matching names',
        colors: ['G', 'U'],
        keyCard: 'Wood Sage',
        description: 'Set up Wood Sage with Brainstorm. Draft extra copies of Howling Wolf and Screaming Seahawk so the first copy can find the others.',
      },
    ],
  },
  CN2: {
    setCode: 'CN2',
    setName: 'Conspiracy: Take the Crown',
    archetypes: [
      {
        name: 'Evasive monarch',
        colors: ['W', 'U'],
        keyCard: 'Ascended Lawmage',
        description: 'Take the crown with Palace Sentinels and steal it back with Ascended Lawmage. Keep a flier untapped to protect your end step draw.',
      },
      {
        name: 'Forced attacks',
        colors: ['U', 'B'],
        keyCard: 'Shipwreck Singer',
        description: 'Make a small creature attack with Shipwreck Singer. Weaken all the attackers before damage and let Thorn of the Black Rose trade with the largest.',
      },
      {
        name: 'Punishing blocks',
        colors: ['B', 'R'],
        keyCard: 'Carnage Gladiator',
        description: 'Attack with menace creatures while Carnage Gladiator is out. An opponent needs two blockers to stop one and loses life for each block.',
      },
      {
        name: 'Melee',
        colors: ['R', 'G'],
        keyCard: 'Gruul War Chant',
        description: 'Send your creatures at different players to grow Menagerie Liberator. Gruul War Chant makes even a small attacker hard to block.',
      },
      {
        name: 'Token counters',
        colors: ['G', 'W'],
        keyCard: 'Juniper Order Ranger',
        description: 'Play Raise the Alarm with Juniper Order Ranger on the battlefield. Each Soldier gets a counter and the Ranger gets two.',
      },
      {
        name: 'Defend the throne',
        colors: ['W', 'B'],
        keyCard: 'Knights of the Black Rose',
        description: 'Knights of the Black Rose makes the crown expensive to steal. Save Kill Shot for an attacker that slips past your blockers.',
      },
      {
        name: 'Spells and scry',
        colors: ['U', 'R'],
        keyCard: 'Stormchaser Chimera',
        description: 'Clear a path for Kiln Fiend with Repulse and Flame Slash. Scry an expensive spell to the top before Stormchaser Chimera deals damage.',
      },
      {
        name: 'Creature recursion',
        colors: ['B', 'G'],
        keyCard: 'Pharika\'s Mender',
        description: 'Trade off Fleshbag Marauder and bring it back with Pharika’s Mender. Reuse creatures with strong enters abilities to outlast the table.',
      },
      {
        name: 'Wide attacks',
        colors: ['R', 'W'],
        keyCard: 'Akroan Hoplite',
        description: 'Raise the Alarm adds two attackers for Akroan Hoplite. Split attacks to grow melee creatures and cast Trumpet Blast once opponents block.',
      },
      {
        name: 'Monstrosity',
        colors: ['G', 'U'],
        keyCard: 'Coiling Oracle',
        description: 'Find extra lands with Coiling Oracle and Explosive Vegetation. Leave mana up for Dismiss or spend it making a Nessian Asp monstrous.',
      },
    ],
  },
  BBD: {
    setCode: 'BBD',
    setName: 'Battlebond',
    archetypes: [
      {
        name: 'Winged reinforcements',
        colors: ['W', 'U'],
        keyCard: 'Jelenn Sphinx',
        description: 'Cast Take Up Arms at the end of the turn. Attack alongside Jelenn Sphinx to turn three small Warriors into a threat while your flier stays back to block.',
      },
      {
        name: 'Bounce and discard',
        colors: ['U', 'B'],
        keyCard: 'Dinrova Horror',
        description: 'Pick off early attackers with Last Gasp. Once their hand is empty, Dinrova Horror can send the same permanent straight from the battlefield to the graveyard.',
      },
      {
        name: 'Warriors with haste',
        colors: ['B', 'R'],
        keyCard: 'Rushblade Commander',
        description: 'Give your Warriors haste with Rushblade Commander. Clear a blocker with Auger Spree so Azra Oddsmaker can turn a hit into two cards.',
        creatureTypes: ['Warrior'],
      },
      {
        name: 'Dragon mana',
        colors: ['R', 'G'],
        keyCard: 'Savage Ventmaw',
        description: 'Ramp into Savage Ventmaw with Fertile Ground. Spend the Dragon’s attack mana on Relentless Hunter before damage or cast another threat after combat.',
      },
      {
        name: 'Support and flight',
        colors: ['G', 'W'],
        keyCard: 'Enduring Scalelord',
        description: 'Use Lead by Example to give Lightwalker flying and grow Enduring Scalelord. Steppe Glider can send another creature with a counter over the blockers.',
      },
      {
        name: 'Warrior tokens',
        colors: ['W', 'B'],
        keyCard: 'Blaring Recruiter',
        description: 'Find Blaring Captain with Blaring Recruiter. Make Warriors on the opponent’s end step, then attack with the Captain to pump the whole squad.',
        creatureTypes: ['Warrior'],
      },
      {
        name: 'Chakram volleys',
        colors: ['U', 'R'],
        keyCard: 'Chakram Slinger',
        description: 'Activate Chakram Slinger before casting a cheap spell on your turn. Chakram Retriever untaps the Slinger so you can fire again.',
      },
      {
        name: 'Deathtouch counters',
        colors: ['B', 'G'],
        keyCard: 'Soulblade Corrupter',
        description: 'Put counters on two smaller creatures with Soulblade Renewer. Attack alongside Soulblade Corrupter to make even a small attacker trade for a larger blocker.',
      },
      {
        name: 'Tapping blockers',
        colors: ['R', 'W'],
        keyCard: 'Proud Mentor',
        description: 'Tap the largest blocker with Proud Mentor before combat. Impetuous Protege gets a power boost when it attacks, and Aurora Champion can clear another blocker.',
      },
      {
        name: 'Weaver ramp',
        colors: ['G', 'U'],
        keyCard: 'Ley Weaver',
        description: 'Enchant a land with Fertile Ground and untap it with Ley Weaver. Use the extra mana to draw two cards with Lore Weaver.',
      },
    ],
  },
  MH1: {
    setCode: 'MH1',
    setName: 'Modern Horizons',
    archetypes: [
      {
        name: 'Flicker',
        colors: ['W', 'U'],
        keyCard: 'Soulherder',
        description: 'Use Soulherder to blink another creature you control at the beginning of your end step. Reuse Man-o’-War to clear blockers or draw an extra card with Pondering Mage.',
      },
      {
        name: 'Ninjas',
        colors: ['U', 'B'],
        keyCard: 'Ingenious Infiltrator',
        description: 'Lead with an evasive one-drop and swap it for a Ninja after blocks. Replay Faerie Seer to set up the next draw.',
        creatureTypes: ['Ninja'],
      },
      {
        name: 'Goblins',
        colors: ['B', 'R'],
        keyCard: 'Munitions Expert',
        description: 'Build a crowd of Goblins and changelings. Flash in Munitions Expert before combat damage to pick off a blocker.',
        creatureTypes: ['Goblin'],
      },
      {
        name: 'Lands in the graveyard',
        colors: ['R', 'G'],
        keyCard: 'Ruination Rioter',
        description: 'Cycle spare lands and sacrifice lands for mana. Every land in your graveyard makes Ruination Rioter a more dangerous trade.',
      },
      {
        name: 'Creature tokens',
        colors: ['G', 'W'],
        keyCard: 'Good-Fortune Unicorn',
        description: 'Follow Good-Fortune Unicorn with cards that make several creatures. Each Soldier from Recruit the Worthy triggers the Unicorn to give it a +1/+1 counter.',
      },
      {
        name: 'Changelings',
        colors: ['W', 'B'],
        keyCard: 'Etchings of the Chosen',
        description: 'Choose the creature type you have most of and let changelings fill out the ranks. Etchings of the Chosen turns a spare token into protection for your best attacker.',
      },
      {
        name: 'Extra draws',
        colors: ['U', 'R'],
        keyCard: 'Thundering Djinn',
        description: 'Draw extra cards before combat to grow Eyekite and increase the damage from Thundering Djinn. Cycling lets even a spare land help.',
      },
      {
        name: 'Graveyard creatures',
        colors: ['B', 'G'],
        keyCard: 'Rotwidow Pack',
        description: 'Trade creatures early and mill more with Winding Way. Rotwidow Pack turns those creature cards into Spiders that hold off fliers and drain the opponent.',
      },
      {
        name: 'Slivers',
        colors: ['R', 'W'],
        keyCard: 'Lavabelly Sliver',
        description: 'Draft Slivers and changelings to share abilities across the team. Lavabelly Sliver can finish the game even when attacking would cost you creatures.',
        creatureTypes: ['Sliver'],
      },
      {
        name: 'Snow',
        colors: ['G', 'U'],
        keyCard: 'Abominable Treefolk',
        description: 'Pick snow basics alongside your spells. They grow Abominable Treefolk and let Ice-Fang Coatl trade with creatures many times its size.',
      },
    ],
  },
  MH2: {
    setCode: 'MH2',
    setName: 'Modern Horizons 2',
    archetypes: [
      {
        name: 'Affinity',
        colors: ['W', 'U'],
        keyCard: 'Ethersworn Sphinx',
        description: 'Artifact lands discount your affinity spells while tapping for mana. Cast Ethersworn Sphinx early and cascade into another threat.',
      },
      {
        name: 'Discard',
        colors: ['U', 'B'],
        keyCard: 'Lazotep Chancellor',
        description: 'Use repeatable discard outlets to improve your hand. Leave one mana open for Lazotep Chancellor so each discard can also build a Zombie Army.',
      },
      {
        name: 'Madness',
        colors: ['B', 'R'],
        keyCard: 'Rakdos Headliner',
        description: 'Attack early with Rakdos Headliner, then discard a madness spell to pay echo. Budget the mana to cast that spell during upkeep.',
      },
      {
        name: 'Domain ramp',
        colors: ['R', 'G'],
        keyCard: 'Road // Ruin',
        description: 'Find another basic land type with Road to improve domain spells. Cast Ruin from the graveyard to kill a creature as your land count grows.',
      },
      {
        name: 'Outlast and proliferate',
        colors: ['G', 'W'],
        keyCard: 'Arcus Acolyte',
        description: 'Spread +1/+1 counters across several creatures with outlast. Proliferate with Smell Fear before the fight to help your creature survive.',
      },
      {
        name: 'Reanimation',
        colors: ['W', 'B'],
        keyCard: 'Graceful Restoration',
        description: 'Discard a large creature or trade off smaller ones. Graceful Restoration can return one big threat or two creatures with power 2 or less.',
      },
      {
        name: 'Delirium',
        colors: ['U', 'R'],
        keyCard: 'Prophetic Titan',
        description: 'Discard or trade an artifact creature to put two card types in the graveyard at once. Reach four types and Prophetic Titan deals damage while finding your next spell.',
      },
      {
        name: 'Token sacrifice',
        colors: ['B', 'G'],
        keyCard: 'Ravenous Squirrel',
        description: 'Spend Food, Clues and Treasures to grow Ravenous Squirrel. Keep an extra token to sacrifice when you need another card.',
      },
      {
        name: 'Modular',
        colors: ['R', 'W'],
        keyCard: 'Arcbound Shikari',
        description: 'Keep an artifact creature in reserve to receive counters from a dying attacker. Arcbound Shikari spreads counters across the rest of your artifact creatures.',
      },
      {
        name: 'Token conversion',
        colors: ['G', 'U'],
        keyCard: 'Combine Chrysalis',
        description: 'Make Food, Clues and Treasures, then turn one per turn into a 4/4 Beast with Combine Chrysalis. Your creature tokens fly as long as the Chrysalis stays in play.',
      },
    ],
  },
  MH3: {
    setCode: 'MH3',
    setName: 'Modern Horizons 3',
    archetypes: [
      {
        name: 'Energy Exalted',
        colors: ['W', 'U'],
        keyCard: 'Emissary of Soulfire',
        description: 'Bank energy and spend it to stack exalted counters, then send one well-equipped attacker in alone each turn. A tempo deck backed by flyers and flicker effects that turns a single threat into a lethal clock.',
      },
      {
        name: 'Draw-Discard Graveyard',
        colors: ['U', 'B'],
        keyCard: 'Horrid Shadowspinner',
        description: 'Loot, wheel, and discard to fill the graveyard, then cash it in for recursion and threats that reward a stocked yard. A grindy control deck that always finds the right answer.',
      },
      {
        name: 'Artifact Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Pyretic Rebirth',
        description: 'Sacrifice artifacts and creatures for value, then bring the best ones back while their mana value doubles as removal. An attrition deck that turns every death into a fresh card.',
      },
      {
        name: 'Eldrazi Ramp',
        colors: ['R', 'G'],
        keyCard: 'Titans\' Vanguard',
        description: 'Ramp into devoid and colorless Eldrazi, using Eldrazi Spawn and Scion tokens to bridge the gap, then grow the whole colorless board and trample through. A big-mana deck that goes over the top of everything else.',
        creatureTypes: ['Eldrazi'],
      },
      {
        name: 'Auras & Equipment',
        colors: ['G', 'W'],
        keyCard: 'Golden-Tail Trainer',
        description: 'Suit up creatures with Auras, Equipment, and counters, then swing with a modified team that gets bigger together. An aggressive voltron-style deck where every modification pays off twice.',
      },
      {
        name: 'Modified Counters',
        colors: ['W', 'B'],
        keyCard: 'Ondu Knotmaster',
        description: 'Spread +1/+1 counters and other modifications across a lifelinking board, then profit when modified creatures trade off. A sticky midrange deck that drains value out of every combat.',
      },
      {
        name: 'Energy Artifacts',
        colors: ['U', 'R'],
        keyCard: 'Izzet Generatorium',
        description: 'Pile up energy from artifacts and spells, then spend it in big bursts for card draw, damage, and tempo. A spells-and-artifacts deck that turns every energy payoff into extra value.',
      },
      {
        name: '+1/+1 Counters',
        colors: ['B', 'G'],
        keyCard: 'Cursed Wombat',
        description: 'Put +1/+1 counters everywhere and add one more each time, adapting and growing an unstoppable board. A resilient midrange deck that outsizes the opponent turn after turn.',
      },
      {
        name: 'Energy Go-Wide',
        colors: ['R', 'W'],
        keyCard: 'Scurry of Gremlins',
        description: 'Flood the board with small creatures and tokens, convert the crowd into energy, then pump the team and give it haste for a sudden alpha strike. A go-wide aggro deck that closes games fast.',
      },
      {
        name: 'Lands Value',
        colors: ['G', 'U'],
        keyCard: 'Planar Genesis',
        description: 'Hit every land drop and play the modal double-faced spell lands as either half, rewarding landfall and lands entering with card advantage. A flexible value deck that never misses a beat.',
      },
    ],
  },
  NEO: {
    setCode: 'NEO',
    setName: 'Kamigawa: Neon Dynasty',
    archetypes: [
      {
        name: 'Vehicles',
        colors: ['W', 'U'],
        keyCard: "Prodigy's Prototype",
        description: 'Crew Vehicles with Pilot tokens and small fliers, then swing with artifacts that outsize every blocker. A tempo deck that pairs evasive threats with cheap interaction.',
      },
      {
        name: 'Ninjas',
        colors: ['U', 'B'],
        keyCard: 'Silver-Fur Master',
        description: 'Slip cheap evasive creatures past blockers, then swap them for Ninjas with ninjutsu for bigger hits and combat-damage triggers. A tricky tempo deck that rewards unblocked attackers.',
        creatureTypes: ['Ninja', 'Rogue'],
      },
      {
        name: 'Artifact Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Oni-Cult Anvil',
        description: 'Make artifact tokens and cheap artifacts, then sacrifice them for damage, cards and more bodies. An aggressive attrition deck that turns every artifact leaving play into value.',
      },
      {
        name: 'Modified',
        colors: ['R', 'G'],
        keyCard: 'Invigorating Hot Spring',
        description: 'Load creatures with +1/+1 counters, Equipment and Auras so modified payoffs switch on, then attack with an oversized team. A stompy aggro deck that makes every modification count twice.',
      },
      {
        name: 'Enchantments',
        colors: ['G', 'W'],
        keyCard: 'Jukai Naturalist',
        description: 'Fill the board with Shrines, Sagas and enchantment creatures, cast more cheaply with enchantment cost reducers. A go-wide midrange deck that grows stronger with each enchantment it adds.',
      },
      {
        name: 'Artifacts & Enchantments',
        colors: ['W', 'B'],
        keyCard: 'Naomi, Pillar of Order',
        description: 'Keep both an artifact and an enchantment in play to turn on payoffs that make vigilant Samurai tokens. A midrange deck that wins by building a diverse board and grinding value from it.',
      },
      {
        name: 'Artifacts Tempo',
        colors: ['U', 'R'],
        keyCard: 'Enthusiastic Mechanaut',
        description: 'Chain cheap artifacts and artifact creatures, using cost reducers to deploy them early and spell payoffs to keep up the pressure. A fast tempo deck that floods the board with machines.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Gloomshrieker',
        description: 'Trade creatures freely, then return permanents and enchantments from the graveyard to hand and battlefield. A grindy midrange deck that out-values the opponent in long games.',
      },
      {
        name: 'Samurai & Warriors',
        colors: ['R', 'W'],
        keyCard: 'Asari Captain',
        description: 'Attack with lone Samurai and Warriors that grow when they swing alone, backed by haste and combat tricks. A fast aggro deck that pushes damage one big attacker at a time.',
        creatureTypes: ['Samurai', 'Warrior'],
      },
      {
        name: 'Channel Ramp',
        colors: ['G', 'U'],
        keyCard: 'Colossal Skyturtle',
        description: 'Ramp with lands and mana creatures, use channel cards as flexible spells early and big bodies late. A value-ramp deck that wins with large fliers and Spirits.',
      },
    ],
  },
  SNC: {
    setCode: 'SNC',
    setName: 'Streets of New Capenna',
    archetypes: [
      {
        name: 'Brokers',
        colors: ['W', 'U', 'G'],
        keyCard: 'Disciplined Duelist',
        description: 'Protect your best creatures with shield counters and keep them in play, trading favorably while their counters soak up removal and combat damage. A resilient midrange deck that grinds out value from a few well-guarded threats.',
      },
      {
        name: 'Obscura',
        colors: ['W', 'U', 'B'],
        keyCard: 'Queza, Augur of Agonies',
        description: 'Connive to loot through your deck and grow your evasive Rogues, while Queza drains the opponent with every card you draw. A tempo deck that flies over the top and turns every card drawn into pressure.',
      },
      {
        name: 'Maestros',
        colors: ['U', 'B', 'R'],
        keyCard: 'Cormela, Glamour Thief',
        description: 'Sacrifice creatures to casualty for copied spells, and lean on instants and sorceries to control the board. A spell-heavy control deck whose removal and card selection buy time for doubled payoffs.',
      },
      {
        name: 'Riveteers',
        colors: ['B', 'R', 'G'],
        keyCard: 'Mr. Orfeo, the Boulder',
        description: 'Blitz in hasty creatures that draw cards when they die, and feed expendable bodies to sacrifice payoffs. An aggressive attrition deck that keeps the hand full while it attacks every turn.',
      },
      {
        name: 'Cabaretti',
        colors: ['R', 'G', 'W'],
        keyCard: 'Rocco, Cabaretti Caterer',
        description: 'Flood the board with Citizen tokens and creatures, turning every arrival into an alliance bonus. A go-wide aggro deck that pumps its crowd and swarms past blockers.',
      },
      {
        name: 'Counters Flyers',
        colors: ['W', 'U'],
        keyCard: 'Metropolis Angel',
        description: 'Put shield and +1/+1 counters on your creatures, then reward attacking with them. An evasive tempo deck that draws cards each time its marked creatures go in.',
      },
      {
        name: 'Graveyard Value',
        colors: ['U', 'B'],
        keyCard: 'Syndicate Infiltrator',
        description: 'Fill your graveyard with cards of many different mana values to switch on bonuses that need five or more. A patient control deck that loots, trades and grows stronger the longer the game goes.',
      },
      {
        name: 'Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Forge Boss',
        description: 'Sacrifice creatures for value and to fuel casualty, draining or burning the opponent each time something goes to the graveyard. An aggressive deck that turns every expendable body into damage.',
      },
      {
        name: 'Treasure Ramp',
        colors: ['R', 'G'],
        keyCard: 'Stimulus Package',
        description: 'Make Treasure tokens, crack them for ramp and fixing, and spend them on big threats or payoffs that care about sacrificing them. A midrange ramp deck that outsizes opponents ahead of schedule.',
      },
      {
        name: 'Citizens',
        colors: ['G', 'W'],
        keyCard: 'Darling of the Masses',
        description: 'Create a stream of Citizen tokens and pump them with Citizen lords and Equipment. A go-wide aggro deck that overwhelms blockers with a growing crowd.',
        creatureTypes: ['Citizen'],
      },
    ],
  },
  DMU: {
    setCode: 'DMU',
    setName: 'Dominaria United',
    archetypes: [
      {
        name: 'Spells Tempo',
        colors: ['W', 'U'],
        keyCard: 'Raff, Weatherlight Stalwart',
        description: 'Cast instants and sorceries to tap your team for cards and make Soldier tokens, then pump the board with flyers on top. A tempo deck that grinds value out of every spell.',
      },
      {
        name: 'Spells Recursion',
        colors: ['U', 'B'],
        keyCard: 'Vohar, Vodalian Desecrator',
        description: 'Loot instants and sorceries into the graveyard, recast them later, and drain the opponent with every spell. A patient control deck that wins the long game on card quality.',
      },
      {
        name: 'Sacrifice Aggro',
        colors: ['B', 'R'],
        keyCard: 'Garna, Bloodfist of Keld',
        description: 'Attack with expendable creatures and tokens, then turn each one that dies into a card or a point of damage. An aggressive attrition deck that profits from every trade.',
      },
      {
        name: 'Domain Stompy',
        colors: ['R', 'G'],
        keyCard: 'Radha, Coalition Warlord',
        description: 'Assemble basic land types for domain, then tap your creatures to turn that domain count into big pumps. A stompy midrange deck whose threats grow with every land type.',
      },
      {
        name: 'Tokens',
        colors: ['G', 'W'],
        keyCard: 'Queen Allenal of Ruadach',
        description: 'Go wide with Soldier tokens, then grow the team with counters and creature-count payoffs. A swarm deck whose board outsizes every blocker.',
      },
      {
        name: 'Sacrifice Drain',
        colors: ['W', 'B'],
        keyCard: 'Elas il-Kor, Sadistic Pilgrim',
        description: 'Flood the board with small creatures, sacrifice them for value, and drain the opponent each time one enters or dies. A grindy midrange deck that pulls ahead on life.',
      },
      {
        name: 'Spells Aggro',
        colors: ['U', 'R'],
        keyCard: 'Balmor, Battlemage Captain',
        description: 'Chain cheap instants and sorceries to pump and give trample to the whole team, with flash and copy effects for reach. A tempo deck that turns every spell into extra damage.',
      },
      {
        name: 'Lands Graveyard',
        colors: ['B', 'G'],
        keyCard: 'Uurg, Spawn of Turg',
        description: 'Surveil and sacrifice lands to fill the graveyard, then recur creatures with domain and grow graveyard-sized threats. A grindy midrange deck built to outlast the opponent.',
      },
      {
        name: 'Power Aggro',
        colors: ['R', 'W'],
        keyCard: 'Baird, Argivian Recruiter',
        description: 'Curve out with cheap attackers and pump them above their base power to make Soldier tokens each turn. A fast aggro deck that snowballs every combat.',
      },
      {
        name: 'Domain Ramp',
        colors: ['G', 'U'],
        keyCard: 'Tatyova, Steward of Tides',
        description: "Ramp into all five basic land types and the set's biggest domain payoffs, then turn lands into flying creatures. A ramp deck that wins with an oversized late game.",
      },
    ],
  },
  BRO: {
    setCode: 'BRO',
    setName: "The Brothers' War",
    archetypes: [
      {
        name: 'Soldiers',
        colors: ['W', 'U'],
        keyCard: 'Yotian Tactician',
        description: "Build a board of Soldiers and Soldier tokens, then pump them with lords and fly over stalled boards. A go-wide tempo deck that turns cheap bodies into a sturdy, evasive army.",
        creatureTypes: ['Soldier'],
      },
      {
        name: 'Card Draw',
        colors: ['U', 'B'],
        keyCard: 'Evangel of Synthesis',
        description: "Draw two or more cards each turn to switch on payoffs that grow and grant menace, while removal handles the opponent's threats. A grindy control deck that wins on card advantage.",
      },
      {
        name: 'Artifact Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Junkyard Genius',
        description: "Make Powerstones and cheap artifacts, then sacrifice them and spare creatures for damage, cards and a hasty, menacing alpha strike. An aggressive attrition deck that cashes in every expendable permanent.",
      },
      {
        name: 'Powerstone Ramp',
        colors: ['R', 'G'],
        keyCard: 'Arbalest Engineers',
        description: "Ramp with Powerstone tokens into huge artifact creatures and prototype threats, using flexible enters-the-battlefield effects along the way. A big midrange deck that outsizes the board.",
      },
      {
        name: 'Artifact Counters',
        colors: ['G', 'W'],
        keyCard: 'Yotian Dissident',
        description: "Play a steady stream of artifacts and spread +1/+1 counters over your team each time one enters. A go-wide midrange deck whose creatures keep getting bigger.",
      },
      {
        name: 'Small Recursion',
        colors: ['W', 'B'],
        keyCard: 'Hero of the Dunes',
        description: "Curve out with cheap artifacts and creatures, then return the ones that die from your graveyard and pump everything with mana value 3 or less. An aggressive value deck that never runs out of bodies.",
      },
      {
        name: 'Noncreature Spells',
        colors: ['U', 'R'],
        keyCard: 'Third Path Iconoclast',
        description: "Chain instants, sorceries and noncreature artifacts, making a Soldier token with each one. A spells deck that builds a board while it interacts.",
      },
      {
        name: 'Creatures Die',
        colors: ['B', 'G'],
        keyCard: 'Skyfisher Spider',
        description: "Sacrifice and trade creatures for value, fill the graveyard and cash it in with reach blockers and removal. A grindy midrange deck that wins long games of attrition.",
      },
      {
        name: 'Go-Wide Aggro',
        colors: ['R', 'W'],
        keyCard: 'Fallaji Vanguard',
        description: "Flood the board with first strikers and tokens, and boost an attacker every time a creature enters. A fast aggro deck that punishes slow starts.",
      },
      {
        name: 'Big Artifacts',
        colors: ['G', 'U'],
        keyCard: 'Battery Bearer',
        description: "Turn your creatures into artifact-mana sources and ramp into expensive artifacts that draw cards as they're cast. A ramp deck that wins with the biggest machines in the set.",
      },
    ],
  },
  MAT: {
    setCode: 'MAT',
    setName: 'March of the Machine: The Aftermath',
    archetypes: [
      {
        name: 'Legends Matter',
        colors: ['W', 'U'],
        keyCard: 'Gold-Forged Thopteryx',
        description: 'Play legendary creatures and protect them with ward from Gold-Forged Thopteryx while the lifelinking Thopteryx keeps you ahead. A midrange deck whose legends are hard to answer and hit hard once they stick.',
      },
      {
        name: 'Death Rewards',
        colors: ['W', 'B'],
        keyCard: 'Feast of the Victorious Dead',
        description: 'Trade creatures off in combat and turn every death into life and +1/+1 counters at your end step. An attrition deck that comes out of each exchange with a bigger, healthier board.',
      },
      {
        name: 'Artifact & Enchantment Value',
        colors: ['R', 'W'],
        keyCard: 'Campus Renovation',
        description: 'Lean on artifacts and enchantments, rebuy them from the graveyard and dig with impulse draw. A value-rich midrange deck that keeps replaying its best permanents.',
      },
      {
        name: 'Graveyard Recursion',
        colors: ['G', 'W'],
        keyCard: 'Cosmic Rebirth',
        description: 'Let cheap permanents trade or die, then bring them back with recursion while gaining life. A grindy midrange deck that wins the long game by refusing to run out of threats.',
      },
    ],
  },
  GRN: {
    setCode: 'GRN',
    setName: 'Guilds of Ravnica',
    archetypes: [
      {
        name: 'Boros Mentor',
        colors: ['W', 'R'],
        keyCard: 'Boros Challenger',
        description: 'Attack every turn with mentor creatures, putting +1/+1 counters on smaller attackers as they swing alongside, and back the assault with tokens and combat tricks. A fast aggro deck that grows its own army in combat.',
      },
      {
        name: 'Dimir Surveil',
        colors: ['U', 'B'],
        keyCard: 'Dimir Spybug',
        description: 'Surveil to sculpt your draws and stock your graveyard, triggering payoffs that grow or reward you each time you do. A controlling tempo deck of evasive threats, removal and card selection.',
      },
      {
        name: 'Golgari Undergrowth',
        colors: ['B', 'G'],
        keyCard: 'Molderhulk',
        description: 'Fill your graveyard with creature cards, then cash them in on undergrowth spells that scale with every creature there and on recursion that brings the best ones back. A grindy midrange deck that wins the long game.',
      },
      {
        name: 'Izzet Spells',
        colors: ['U', 'R'],
        keyCard: 'Wee Dragonauts',
        keyCardSet: 'grn',
        description: 'Load up on instants and sorceries, then jump-start them from the graveyard for a second use while spell payoffs grow and fire off. A spells-matter tempo deck that turns every cheap spell into damage or card advantage.',
      },
      {
        name: 'Selesnya Convoke',
        colors: ['G', 'W'],
        keyCard: 'Ledev Champion',
        description: 'Go wide with tokens and small creatures, then tap them to convoke out big spells ahead of schedule and pump the team. A token swarm deck that overwhelms the board.',
      },
    ],
  },
  RNA: {
    setCode: 'RNA',
    setName: 'Ravnica Allegiance',
    archetypes: [
      {
        name: 'Azorius Addendum',
        colors: ['W', 'U'],
        keyCard: 'Dovin\'s Acuity',
        description: 'Hold the ground with high-toughness creatures and fliers, then cast instants in your main phase for their addendum bonuses. A patient tempo-control deck that wins in the air while taxing and tapping blockers.',
      },
      {
        name: 'Orzhov Afterlife',
        colors: ['W', 'B'],
        keyCard: 'Knight of the Last Breath',
        description: 'Trade creatures freely, since afterlife leaves flying Spirits behind, then sacrifice the leftovers for value and drain. A grindy midrange deck whose board keeps refilling itself.',
      },
      {
        name: 'Rakdos Spectacle',
        colors: ['B', 'R'],
        keyCard: 'Rakdos Firewheeler',
        description: 'Chip in early damage with cheap attackers and pings, then cast spectacle spells at a discount once the opponent has lost life. A relentless aggro deck that turns every point of damage into a cheaper threat.',
      },
      {
        name: 'Gruul Riot',
        colors: ['R', 'G'],
        keyCard: 'Rhythm of the Wild',
        description: 'Curve out with riot and bloodrush creatures, choosing haste or a +1/+1 counter each time, and pump attackers from hand. A stompy aggro deck that wants the biggest creatures attacking every turn.',
      },
      {
        name: 'Simic Adapt',
        colors: ['G', 'U'],
        keyCard: 'Combine Guildmage',
        description: 'Adapt creatures and spread +1/+1 counters, then cash them in on payoffs that reward counters landing. A value-ramp deck whose evolving board outgrows everything across the table.',
      },
    ],
  },
  WAR: {
    setCode: 'WAR',
    setName: 'War of the Spark',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Elite Guardmage',
        description: 'Hold the ground with sturdy creatures and taxing effects while fliers chip in from above. A tempo-control deck that pairs evasive threats with counterspells and card-drawing bodies.',
      },
      {
        name: 'Amass Control',
        colors: ['U', 'B'],
        keyCard: 'Gleaming Overseer',
        description: 'Grow a Zombie Army with amass while removal and bounce keep the opponent off balance. A controlling midrange deck whose Army becomes a single towering threat.',
      },
      {
        name: 'Amass Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Mayhem Devil',
        description: 'Make Zombie Armies and other expendable bodies, then sacrifice them for damage, cards and removal. An aggressive attrition deck that pings the opponent every time a permanent goes to the graveyard.',
      },
      {
        name: 'Big Power Aggro',
        colors: ['R', 'G'],
        keyCard: 'Rubblebelt Rioters',
        description: 'Curve into hasty, high-power creatures and fight or bite away the blockers. A stompy aggro deck that rewards keeping the biggest creature on the board and attacking every turn.',
      },
      {
        name: 'Proliferate Counters',
        colors: ['G', 'W'],
        keyCard: "Huatli's Raptor",
        description: "Spread +1/+1 counters across a wide board and proliferate them, along with your planeswalkers' loyalty. A go-wide midrange deck whose team outgrows every blocker.",
      },
      {
        name: 'Drain Midrange',
        colors: ['W', 'B'],
        keyCard: 'Cruel Celebrant',
        description: 'Trade creatures and planeswalkers freely and drain the opponent each time one of yours dies. A grindy midrange deck backed by efficient removal for the threats that matter.',
      },
      {
        name: 'Spells Amass',
        colors: ['U', 'R'],
        keyCard: 'Invade the City',
        description: 'Fill the graveyard with instants and sorceries, then cash them in for a large Zombie Army. A spells deck that trades burn and card selection for the board until one big attacker ends it.',
      },
      {
        name: 'Deathtouch Value',
        colors: ['B', 'G'],
        keyCard: 'Leyline Prowler',
        description: 'Ramp and fix with mana creatures, then lock up combat with deathtouch and grind out value from removal. A sturdy midrange deck that wins the long game on two-for-ones.',
      },
      {
        name: 'Heroic Aggro',
        colors: ['R', 'W'],
        keyCard: 'Tenth District Legionnaire',
        description: 'Target your own creatures with pump spells and combat tricks to grow them and scry. An aggressive deck that turns every trick into a bigger, harder-hitting attacker.',
      },
      {
        name: 'Proliferate Ramp',
        colors: ['G', 'U'],
        keyCard: 'Merfolk Skydiver',
        description: 'Ramp into creatures with power 4 or greater and draw cards as they land, while proliferate grows counters and loyalty. A value-ramp deck whose late game outclasses everything else.',
      },
    ],
  },
  XLN: {
    setCode: 'XLN',
    setName: 'Ixalan',
    archetypes: [
      {
        name: 'Fliers Tempo',
        colors: ['W', 'U'],
        keyCard: 'Siren Lookout',
        description: 'Fill the skies with Pirate and Dinosaur fliers, then tap or bounce the blockers that could stop them. A tempo deck that races in the air while ground creatures hold the fort.',
      },
      {
        name: 'Pirate Treasure',
        colors: ['U', 'B'],
        keyCard: 'Deadeye Plunderers',
        description: 'Make Treasure with Pirates and spells, then cash it in for bigger artifact-fuelled threats and extra mana. A grindy midrange deck that out-values its opponent in long games.',
        creatureTypes: ['Pirate'],
      },
      {
        name: 'Pirate Raiders',
        colors: ['B', 'R'],
        keyCard: 'Dire Fleet Captain',
        description: 'Attack every turn with cheap Pirates to turn on raid, and let attacking Pirates pump each other. A fast aggro deck backed by removal that keeps the path clear.',
        creatureTypes: ['Pirate'],
      },
      {
        name: 'Dinosaur Stompy',
        colors: ['R', 'G'],
        keyCard: 'Raging Swordtooth',
        description: "Ramp into big trampling Dinosaurs whose enrage abilities punish every block and burn. A stompy midrange deck that simply outsizes the opponent's board.",
        creatureTypes: ['Dinosaur'],
      },
      {
        name: 'Dinosaur Toughness',
        colors: ['G', 'W'],
        keyCard: 'Belligerent Brontodon',
        description: 'Build a wall of high-toughness Dinosaurs, then let them assign combat damage by toughness instead of power. A midrange deck that turns sturdy blockers into big attackers.',
        creatureTypes: ['Dinosaur'],
      },
      {
        name: 'Vampire Lifegain',
        colors: ['W', 'B'],
        keyCard: 'Call to the Feast',
        description: 'Go wide with lifelinking Vampire tokens and drain the opponent whenever the Vampires attack. A go-wide midrange deck that outlasts aggro and races everything else.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Pirate Spells',
        colors: ['U', 'R'],
        keyCard: 'Marauding Looter',
        description: 'Attack with evasive and hasty Pirates to turn on raid, looting and burning your way to the right spells. A tempo deck that wins races with cheap interaction.',
        creatureTypes: ['Pirate'],
      },
      {
        name: 'Explore Value',
        colors: ['B', 'G'],
        keyCard: "Seekers' Squire",
        description: 'Explore to filter draws and grow creatures, filling the graveyard for recursion while removal trades off threats. A grindy midrange deck that wins on card quality.',
      },
      {
        name: 'Sky Aggro',
        colors: ['R', 'W'],
        keyCard: 'Sky Terror',
        description: 'Curve out with aggressive fliers and menace creatures, then push the last points through with combat tricks. A fast aggro deck that ends the game before bigger decks stabilise.',
      },
      {
        name: 'Merfolk Explore',
        colors: ['G', 'U'],
        keyCard: 'Shapers of Nature',
        description: "Build a Merfolk team that explores, hexproofs and stacks +1/+1 counters, then cashes counters in for cards. A go-wide midrange deck whose small creatures outgrow the opponent's.",
        creatureTypes: ['Merfolk'],
      },
    ],
  },
  RIX: {
    setCode: 'RIX',
    setName: 'Rivals of Ixalan',
    archetypes: [
      {
        name: 'Ascend Flyers',
        colors: ['W', 'U'],
        keyCard: 'Resplendent Griffin',
        description: "Go wide with fliers and cheap permanents to reach ten permanents and the city's blessing. Evasive threats carry the damage while ascend bonuses switch on and grow them.",
      },
      {
        name: 'Pirate Ascend',
        colors: ['U', 'B'],
        keyCard: 'Deadeye Brawler',
        description: "Trade with deathtouch Pirates and removal while building toward the city's blessing. A grindy midrange deck whose ascended Pirates turn combat damage into cards.",
        creatureTypes: ['Pirate'],
      },
      {
        name: 'Pirate Raiders',
        colors: ['B', 'R'],
        keyCard: 'Dire Fleet Neckbreaker',
        description: 'Attack every turn with aggressive Pirates to turn on raid, then pump the attackers with Pirate lords. A fast aggro deck backed by cheap removal and Treasure.',
        creatureTypes: ['Pirate'],
      },
      {
        name: 'Dinosaur Stompy',
        colors: ['R', 'G'],
        keyCard: 'Raging Regisaur',
        description: "Ramp into big Dinosaurs and trample over blockers, with enrage creatures that punish every block. A stompy midrange deck that outsizes the opponent's board.",
        creatureTypes: ['Dinosaur'],
      },
      {
        name: 'Dinosaur Ramp',
        colors: ['G', 'W'],
        keyCard: 'Atzocan Seer',
        description: 'Fix and ramp into the largest Dinosaurs, then recur them when they die. A midrange deck that wins on raw size once its top end lands.',
        creatureTypes: ['Dinosaur'],
      },
      {
        name: 'Vampire Lifegain',
        colors: ['W', 'B'],
        keyCard: 'Legion Lieutenant',
        description: 'Build a Vampire army that gains life with every swing and pump it with Vampire lords. A go-wide midrange deck where life gain feeds the payoffs.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Pirate Tempo',
        colors: ['U', 'R'],
        keyCard: 'Storm Fleet Sprinter',
        description: 'Slip unblockable and hasty Pirates through while spells and bounce clear the way. A tempo deck that races with evasion and cheap interaction.',
        creatureTypes: ['Pirate'],
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Jungle Creeper',
        description: 'Fill the graveyard with explore and self-mill, then get creatures back from it. A grindy midrange deck that out-values the opponent in long games.',
      },
      {
        name: 'Dinosaur Aggro',
        colors: ['R', 'W'],
        keyCard: 'Relentless Raptor',
        description: 'Curve out with cheap, aggressive Dinosaurs that must attack, backed by combat tricks. A fast aggro deck that pressures the opponent before bigger decks stabilize.',
        creatureTypes: ['Dinosaur'],
      },
      {
        name: 'Merfolk Counters',
        colors: ['G', 'U'],
        keyCard: 'Merfolk Mistbinder',
        description: "Build a Merfolk team, explore and put +1/+1 counters on it, and pump it with Merfolk lords. A go-wide midrange deck whose small creatures outgrow the opponent's.",
        creatureTypes: ['Merfolk'],
      },
    ],
  },
  AKH: {
    setCode: 'AKH',
    setName: 'Amonkhet',
    archetypes: [
      {
        name: 'Embalm Fliers',
        colors: ['W', 'U'],
        keyCard: 'Aven Wind Guide',
        description: 'Take to the air with fliers embalm your fallen creatures back as tokens later, while Aven Wind Guide gives the tokens wings. A tempo deck that wins the race in the sky and refills its board from the graveyard.',
      },
      {
        name: 'Cycling Control',
        colors: ['U', 'B'],
        keyCard: 'Shadowstorm Vizier',
        description: 'Cycle and discard to smooth your draws and power up payoffs that grow or trigger on every card cycled. A patient control deck that trades removal for threats and wins with evasive fliers.',
      },
      {
        name: '-1/-1 Aggro',
        colors: ['B', 'R'],
        keyCard: 'Merciless Javelineer',
        description: "Curve out with cheap attackers and use -1/-1 counters and discard outlets to shrink or stop the opponent's blockers. A fast, aggressive deck that keeps the way clear for its damage.",
      },
      {
        name: 'Exert Beatdown',
        colors: ['R', 'G'],
        keyCard: 'Khenra Charioteer',
        description: 'Play the biggest creatures on the curve, give them trample and exert them for bigger hits. A stompy midrange deck that overpowers blockers and pushes damage through.',
      },
      {
        name: 'Exert Go-Wide',
        colors: ['G', 'W'],
        keyCard: 'Ahn-Crop Champion',
        description: 'Build a wide board, exert attackers for their bonuses and untap the team with Ahn-Crop Champion. A go-wide aggro deck that attacks every turn and still has blockers.',
      },
      {
        name: 'Zombies',
        colors: ['W', 'B'],
        keyCard: 'Wayward Servant',
        description: 'Fill the board with Zombies and embalmed tokens, draining the opponent each time another Zombie arrives. A grindy midrange deck whose creatures keep coming back.',
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Enigma Drake',
        description: 'Fill the graveyard with instants and sorceries, cast aftermath halves from it, and close with a huge Enigma Drake. A spell-heavy tempo deck that gets two uses out of many cards.',
      },
      {
        name: '-1/-1 Counters',
        colors: ['B', 'G'],
        keyCard: 'Decimator Beetle',
        description: "Put -1/-1 counters on your own creatures for value, then move them onto the opponent's side to grind down their board. A midrange attrition deck that turns every counter into removal.",
      },
      {
        name: 'Attack Aggro',
        colors: ['R', 'W'],
        keyCard: 'Honored Crop-Captain',
        description: 'Curve out with Warriors and cheap attackers and pump the whole attacking team every combat. A fast aggro deck that ends the game before bigger decks stabilize.',
      },
      {
        name: 'Cycling Ramp',
        colors: ['G', 'U'],
        keyCard: 'Weaver of Currents',
        description: "Ramp with mana creatures and Spring // Mind, cycle away what you don't need, and land huge creatures early. A value-ramp deck that outsizes the opponent once its mana is ahead.",
      },
    ],
  },
  HOU: {
    setCode: 'HOU',
    setName: 'Hour of Devastation',
    archetypes: [
      {
        name: 'Aftermath Fliers',
        colors: ['W', 'U'],
        keyCard: 'Farm // Market',
        description: 'Hold the ground with removal for attackers, fly over the top, then cast the aftermath half from the graveyard for extra cards. A controlling tempo deck that gets two spells out of each card.',
      },
      {
        name: 'Discard Control',
        colors: ['U', 'B'],
        keyCard: 'Consign // Oblivion',
        description: "Bounce threats and strip the opponent's hand while cycling and card draw smooth your draws. A grindy control deck that wins once the opponent runs out of cards.",
      },
      {
        name: 'Graveyard Aggro',
        colors: ['B', 'R'],
        keyCard: 'Claim // Fame',
        description: 'Curve out with cheap aggressive creatures, then bring them back from the graveyard and give them haste. A fast aggro deck that keeps its board refilled.',
      },
      {
        name: 'Desert Ramp',
        colors: ['R', 'G'],
        keyCard: 'Struggle // Survive',
        description: 'Play Deserts and extra lands to fuel big creatures and land-count burn. A midrange deck that outsizes the opponent once its mana is ahead.',
      },
      {
        name: 'Go-Wide Aggro',
        colors: ['G', 'W'],
        keyCard: 'Appeal // Authority',
        description: 'Flood the board with creatures and tokens, then pump the whole team or one huge trampler. A go-wide aggro deck that ends games with an alpha strike.',
      },
      {
        name: 'Zombie Attackers',
        colors: ['W', 'B'],
        keyCard: 'Unraveling Mummy',
        description: 'Eternalize Zombie tokens back from the graveyard and arm attacking Zombies with lifelink and deathtouch. A midrange deck that grinds out value from its dead creatures.',
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Spells Prowess',
        colors: ['U', 'R'],
        keyCard: 'Bloodwater Entity',
        description: 'Cast cheap instants and sorceries to pump prowess creatures, then recycle the best spells from the graveyard. A tempo deck that races with evasive threats.',
      },
      {
        name: '-1/-1 Counters',
        colors: ['B', 'G'],
        keyCard: 'Obelisk Spider',
        description: "Spread -1/-1 counters through combat and removal to shrink the opponent's creatures and drain them. A grindy midrange deck that turns every counter into reach.",
      },
      {
        name: 'Exert Aggro',
        colors: ['R', 'W'],
        keyCard: 'Resolute Survivors',
        description: 'Exert attackers every turn for bigger swings and payoffs that drain and gain on each exert. A fast aggro deck that pressures the opponent before bigger decks stabilize.',
      },
      {
        name: 'Card Draw Ramp',
        colors: ['G', 'U'],
        keyCard: 'River Hoopoe',
        description: "Ramp into big creatures and cycle away what you don't need, then sink extra mana into card draw. A midrange deck that out-values the opponent in long games.",
      },
    ],
  },
  KLD: {
    setCode: 'KLD',
    setName: 'Kaladesh',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Cloudblazer',
        description: 'Hold the ground with sturdy artifacts and Servo-making fabricators, then win in the air with flying creatures and Thopters. A tempo deck that trades cheap blockers for time while evasive threats close the game.',
      },
      {
        name: 'Artifact Control',
        colors: ['U', 'B'],
        keyCard: 'Contraband Kingpin',
        description: 'Lean on artifacts and removal to grind the opponent out, filtering draws with scry and card advantage. A patient control deck that wins with lifelink and value from every artifact it plays.',
      },
      {
        name: 'Artifact Aggro',
        colors: ['B', 'R'],
        keyCard: 'Unlicensed Disintegration',
        description: 'Curve out with cheap artifacts and aggressive creatures, then punish blockers with removal that rewards controlling an artifact. A fast deck that turns its artifact count into damage and reach.',
      },
      {
        name: 'Energy Aggro',
        colors: ['R', 'G'],
        keyCard: 'Voltaic Brawler',
        description: 'Bank energy from early creatures and spend it to pump attackers past blockers. A stompy aggro deck that keeps attacking and turns every energy payoff into extra damage.',
      },
      {
        name: 'Go Wide',
        colors: ['G', 'W'],
        keyCard: 'Engineered Might',
        description: 'Fabricate Servos and +1/+1 counters across a wide board, then pump the whole team for an alpha strike. A go-wide midrange deck whose army outsizes every blocker.',
      },
      {
        name: 'Artifact Recursion',
        colors: ['W', 'B'],
        keyCard: 'Restoration Gearsmith',
        description: 'Trade artifacts and creatures early, then return the best ones from the graveyard for another go. A grindy midrange deck that wins the long game on recursion and fabricate value.',
      },
      {
        name: 'Thopter Energy',
        colors: ['U', 'R'],
        keyCard: 'Whirler Virtuoso',
        description: 'Collect energy and convert it into flying Thopter tokens, backed by spells and artifact synergies. A tempo deck that builds an evasive air force while staying interactive.',
      },
      {
        name: '+1/+1 Counters',
        colors: ['B', 'G'],
        keyCard: 'Hazardous Conditions',
        description: "Grow creatures with +1/+1 counters from fabricate and other effects, then sweep the opponent's uncountered board. A midrange deck whose counters both size up its threats and protect them from its own removal.",
      },
      {
        name: 'Vehicles',
        colors: ['R', 'W'],
        keyCard: 'Veteran Motorist',
        description: 'Crew powerful Vehicles with small creatures and Pilots, then attack with oversized artifacts. An aggressive deck that turns every crew member into a bigger threat on the next swing.',
      },
      {
        name: 'Energy Ramp',
        colors: ['G', 'U'],
        keyCard: 'Empyreal Voyager',
        description: 'Ramp and stockpile energy with efficient creatures, then cash it in for big evasive threats and card advantage. A value deck that keeps its energy engine running all game.',
      },
    ],
  },
  AER: {
    setCode: 'AER',
    setName: 'Aether Revolt',
    archetypes: [
      {
        name: 'Fliers Tempo',
        colors: ['W', 'U'],
        keyCard: 'Spire Patrol',
        description: 'Lock down blockers with tap effects and freeze the best attacker, then fly over the top with evasive creatures and Thopters. A tempo deck that buys a turn at a time while its air force closes the game.',
      },
      {
        name: 'Artifact Control',
        colors: ['U', 'B'],
        keyCard: "Tezzeret's Touch",
        description: 'Animate artifacts into 5/5 bodies and grind the opponent out with removal and card advantage. A patient control deck that turns every artifact it plays into a threat or a resource.',
      },
      {
        name: 'Artifact Aggro',
        colors: ['B', 'R'],
        keyCard: 'Weldfast Engineer',
        description: 'Curve out with cheap artifact creatures and pump them each combat, backed by removal that rewards controlling an artifact. A fast deck that turns its artifact count into damage.',
      },
      {
        name: 'Big Stompy',
        colors: ['R', 'G'],
        keyCard: 'Outland Boar',
        description: "Curve into large creatures that small blockers can't stop, then keep attacking. A stompy deck whose bodies outsize the opponent's and keep swinging.",
      },
      {
        name: 'Revolt Value',
        colors: ['G', 'W'],
        keyCard: 'Renegade Rallier',
        description: 'Make permanents leave the battlefield with Servos, Implements and blinks to turn on revolt, then reap bigger bodies and recursion. A midrange deck that converts every trade into extra value.',
      },
      {
        name: 'Revolt Sacrifice',
        colors: ['W', 'B'],
        keyCard: 'Hidden Stockpile',
        description: 'Sacrifice Servos and creatures to trigger revolt each turn, refilling the board with tokens and draining value. A grindy midrange deck that never runs out of fodder.',
      },
      {
        name: 'Improvise Thopters',
        colors: ['U', 'R'],
        keyCard: 'Maverick Thopterist',
        description: 'Flood the board with artifacts and tap them to improvise out spells ahead of curve, building a flying Thopter air force. A tempo deck that turns cheap artifacts into early threats.',
      },
      {
        name: '+1/+1 Counters',
        colors: ['B', 'G'],
        keyCard: 'Winding Constrictor',
        description: 'Put +1/+1 counters on everything and grow them further with payoffs that add an extra counter, while removal clears the way. A midrange deck whose creatures grow out of reach.',
      },
      {
        name: 'Vehicles',
        colors: ['R', 'W'],
        keyCard: 'Renegade Wheelsmith',
        description: 'Crew Vehicles with small creatures and stop blockers as your crew taps, then attack with oversized artifacts. An aggressive deck that turns every crew member into a bigger swing.',
      },
      {
        name: 'Energy Value',
        colors: ['G', 'U'],
        keyCard: 'Rogue Refiner',
        description: 'Bank energy from creatures that draw cards, then spend it on bigger threats and tricks. A value midrange deck that out-cards the opponent while its energy engine runs.',
      },
    ],
  },
  SOI: {
    setCode: 'SOI',
    setName: 'Shadows over Innistrad',
    archetypes: [
      {
        name: 'Spirit Fliers',
        colors: ['W', 'U'],
        keyCard: 'Spectral Shepherd',
        description: 'Build an air force of Spirits and other fliers, then rebuy their enter-the-battlefield value by bouncing and blinking them. An evasive tempo deck that races in the sky.',
        creatureTypes: ['Spirit'],
      },
      {
        name: 'Zombie Self-Mill',
        colors: ['U', 'B'],
        keyCard: 'Prized Amalgam',
        description: 'Mill and loot your own library to fill the graveyard, then bring Zombies back from it. A grindy value deck that treats the graveyard as a second hand.',
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Vampire Madness',
        colors: ['B', 'R'],
        keyCard: 'Olivia, Mobilized for War',
        description: 'Discard cards on purpose to cast madness spells cheaply and turn each discard into Vampire growth and haste. An aggressive deck that turns every rummage into tempo.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Werewolves',
        colors: ['R', 'G'],
        keyCard: "Ulrich's Kindred",
        description: 'Play Human Werewolves that transform into bigger night faces when a turn passes with no spells cast, and pump the Wolves and Werewolves together. A stompy aggro deck that punishes slow turns.',
        creatureTypes: ['Werewolf'],
      },
      {
        name: 'Humans',
        colors: ['G', 'W'],
        keyCard: "Sigarda, Heron's Grace",
        description: 'Build a board of Humans and back them with boosts and Equipment that reward the townsfolk. A midrange creature deck that goes wide and outgrows the monsters.',
        creatureTypes: ['Human'],
      },
      {
        name: 'Skulk Aggro',
        colors: ['W', 'B'],
        keyCard: 'Behind the Scenes',
        description: 'Attack with small, hard-to-block creatures that skulk past bigger blockers, gaining life and making Spirits along the way. An aggressive deck that keeps chipping in while the board stalls.',
      },
      {
        name: 'Spells & Madness',
        colors: ['U', 'R'],
        keyCard: 'Fevered Visions',
        description: 'Chain cheap instants and sorceries, loot extra cards into madness, and reuse spells from the graveyard. A tempo deck that out-cards the opponent and burns them out.',
      },
      {
        name: 'Delirium',
        colors: ['B', 'G'],
        keyCard: 'Autumnal Gloom',
        description: 'Put cards of four or more types into the graveyard with self-mill and sacrifice to switch on delirium, making every payoff bigger. A grindy midrange deck that wins the long game.',
      },
      {
        name: 'Equipment Aggro',
        colors: ['R', 'W'],
        keyCard: 'Nahiri, the Harbinger',
        description: 'Curve out with efficient attackers, suit them up with Equipment and use combat tricks on blockers to keep attacking. A fast aggro deck that ends the game before the horrors arrive.',
      },
      {
        name: 'Clues',
        colors: ['G', 'U'],
        keyCard: 'Ongoing Investigation',
        description: 'Investigate for Clues, then cash them in for cards and payoffs that trigger whenever you sacrifice one. A value midrange deck that never runs out of gas.',
      },
    ],
  },
  EMN: {
    setCode: 'EMN',
    setName: 'Eldritch Moon',
    archetypes: [
      {
        name: 'Spirit Fliers',
        colors: ['W', 'U'],
        keyCard: 'Spell Queller',
        description: 'Flash in Spirits and other fliers at instant speed, then protect the air force with tempo spells that bounce or tap blockers. An evasive tempo deck that wins races in the sky.',
        creatureTypes: ['Spirit'],
      },
      {
        name: 'Zombie Self-Mill',
        colors: ['U', 'B'],
        keyCard: 'Gisa and Geralf',
        description: 'Fill the graveyard with self-mill and looting, recur Zombies from it, and sacrifice spare bodies to emerge big Eldrazi early. A grindy value deck that treats the graveyard as a second hand.',
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Vampire Madness',
        colors: ['B', 'R'],
        keyCard: 'Bloodhall Priest',
        description: 'Discard cards on purpose to cast madness spells cheaply and empty your hand for payoffs like Bloodhall Priest, backed by Vampires that reward each discard. An aggressive deck that turns every rummage into tempo.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Werewolves',
        colors: ['R', 'G'],
        keyCard: 'Ulrich of the Krallenhorde',
        description: 'Play Human Werewolves that transform into bigger night faces when a turn passes with no spells cast, then pressure the opponent while they hold back. A stompy aggro deck that punishes slow turns.',
        creatureTypes: ['Werewolf'],
      },
      {
        name: 'Humans',
        colors: ['G', 'W'],
        keyCard: "Heron's Grace Champion",
        description: 'Build a board of Humans and pump them with team-wide boosts that reward going wide. A midrange creature deck whose humble townsfolk outgrow the monsters.',
        creatureTypes: ['Human'],
      },
      {
        name: 'Go-Wide Attackers',
        colors: ['W', 'B'],
        keyCard: 'Campaign of Vengeance',
        description: 'Flood the board with cheap creatures and tokens, then attack with all of them so each attacker drains the opponent. An aggressive go-wide deck that wins through stalled boards.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Mercurial Geists',
        description: 'Chain cheap instants and sorceries that reward each cast, growing prowess-style creatures and burning the opponent out. A tempo deck that wins on the turn it casts two spells.',
      },
      {
        name: 'Delirium',
        colors: ['B', 'G'],
        keyCard: 'Mournwillow',
        description: 'Put cards of four or more types into the graveyard to switch on delirium, making every payoff bigger. A grindy midrange deck that wins the long game with powered-up creatures and removal.',
      },
      {
        name: 'Aggro',
        colors: ['R', 'W'],
        keyCard: 'Ride Down',
        description: 'Curve out with efficient attackers and use combat tricks and removal on blockers to keep attacking. A fast aggro deck that ends the game before the Eldrazi arrive.',
      },
      {
        name: 'Emerge',
        colors: ['G', 'U'],
        keyCard: 'Wretched Gryff',
        description: 'Play cheap creatures with value on entering or dying, then sacrifice them to emerge Eldrazi for a fraction of their cost. A ramp-flavoured value deck that cashes every body into a bigger threat.',
      },
    ],
  },
  THS: {
    setCode: 'THS',
    setName: 'Theros',
    archetypes: [
      {
        name: 'Heroic Fliers',
        colors: ['W', 'U'],
        keyCard: 'Battlewise Hoplite',
        description: 'Target heroic creatures like Battlewise Hoplite, Phalanx Leader and Wingsteed Rider with Ordeal of Thassa, Gods Willing and bestow creatures like Hopeful Eidolon, then fly over a stalled ground. A tempo deck that makes one evasive threat bigger every turn.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: 'Shipwreck Singer',
        description: 'Trade early with Omenspeaker and Returned Centaur, answer threats with Dissolve, Sip of Hemlock and Lash of the Whip, and pick off attackers with Shipwreck Singer. A controlling deck that outdraws the opponent with Thassa\'s Bounty in the long game.',
      },
      {
        name: 'Minotaur Aggro',
        colors: ['B', 'R'],
        keyCard: 'Kragma Warcaller',
        description: 'Curve out with Minotaurs like Deathbellow Raider, Felhide Minotaur and Borderland Minotaur, give them haste and extra power with Kragma Warcaller, and finish with Lightning Strike. A fast tribal deck that races before the opponent can stabilize.',
        creatureTypes: ['Minotaur'],
      },
      {
        name: 'Monstrous Beats',
        colors: ['R', 'G'],
        keyCard: 'Destructive Revelry',
        description: 'Play big creatures with monstrosity like Nessian Asp, Ill-Tempered Cyclops and Stoneshock Giant, pump mana into them once the board stalls, and break the opponent\'s Auras with Destructive Revelry. A midrange deck whose top end outsizes everything else.',
      },
      {
        name: 'Heroic Counters',
        colors: ['G', 'W'],
        keyCard: 'Chronicler of Heroes',
        description: 'Grow heroic creatures like Staunch-Hearted Warrior, Wingsteed Rider and Centaur Battlemaster with +1/+1 counters from Auras, tricks and Ordeal of Heliod, so Chronicler of Heroes draws a card. A midrange deck whose creatures outgrow the opponent\'s blockers.',
      },
      {
        name: 'Devotion Drain',
        colors: ['W', 'B'],
        keyCard: 'Sentry of the Underworld',
        description: 'Hold the ground with Baleful Eidolon, fly over with Sentry of the Underworld and Cavalry Pegasus, and stack black permanents so Gray Merchant of Asphodel drains for several. A grindy midrange deck that wins the long game.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Spellheart Chimera',
        description: 'Fill your graveyard with instants and sorceries like Magma Jet, Lightning Strike and Voyage\'s End, scry with Prescient Chimera to power up Flamespeaker Adept, and fly in with Spellheart Chimera. A tempo deck that wins by spells as much as by creatures.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Pharika\'s Mender',
        description: 'Fill your graveyard with Commune with the Gods and Returned Centaur, trade creatures freely, then rebuy creatures and enchantments with Pharika\'s Mender and cast Nemesis of Mortals for cheap. A grindy deck that gets two uses out of every card.',
      },
      {
        name: 'Heroic Aggro',
        colors: ['R', 'W'],
        keyCard: 'Akroan Hoplite',
        description: 'Target heroic creatures like Akroan Crusader and Phalanx Leader with Titan\'s Strength and Gods Willing to go wide and fast, then swing with Akroan Hoplite growing for every attacker. An aggressive deck that ends the game before blockers matter.',
      },
      {
        name: 'Ramp',
        colors: ['G', 'U'],
        keyCard: 'Horizon Chimera',
        description: 'Ramp with Voyaging Satyr and Karametra\'s Acolyte into big creatures like Nessian Asp and Arbor Colossus, while Horizon Chimera and Prognostic Sphinx hold the air. A devotion deck that turns extra mana into the biggest threats on the table.',
      },
    ],
  },
  BNG: {
    setCode: 'BNG',
    setName: 'Born of the Gods',
    archetypes: [
      {
        name: 'Heroic Fliers',
        colors: ['W', 'U'],
        keyCard: 'Ephara\'s Enlightenment',
        description: 'Target heroic fliers like Akroan Skyguard and Chorus of the Tides with Ephara\'s Enlightenment, Auras and bestow creatures, then fly over a stalled ground. A tempo deck that makes one evasive threat bigger every turn.',
      },
      {
        name: 'Inspired Attrition',
        colors: ['U', 'B'],
        keyCard: 'Siren of the Silent Song',
        description: 'Attack with inspired creatures like Siren of the Silent Song, Pain Seer and Forlorn Pseudamma so every untap step strips the opponent\'s hand, draws you cards or makes Zombies, while Bile Blight and Asphyxiate clear the way. A grindy deck that wins the long game.',
      },
      {
        name: 'Minotaur Aggro',
        colors: ['B', 'R'],
        keyCard: 'Ragemonger',
        description: 'Curve out with Minotaurs like Felhide Brawler, Kragma Butcher and Felhide Spiritbinder, cast them cheaply off Ragemonger, and finish with burn. A fast tribal deck that races before the opponent can stabilize.',
        creatureTypes: ['Minotaur'],
      },
      {
        name: 'Tribute Monsters',
        colors: ['R', 'G'],
        keyCard: 'Fanatic of Xenagos',
        description: 'Play tribute creatures like Fanatic of Xenagos, Thunder Brute and Nessian Demolok that leave the opponent a choice between a bigger creature and a painful bonus, then trample through. An aggressive midrange deck that punishes either answer.',
      },
      {
        name: 'Heroic Counters',
        colors: ['G', 'W'],
        keyCard: 'Reap What Is Sown',
        description: 'Spread +1/+1 counters with Reap What Is Sown and heroic creatures like Hero of Leina Tower and Setessan Oathsworn, and go wide with Vanguard of Brimaz\'s Cat Soldier tokens. A midrange deck whose creatures outgrow the opponent\'s blockers.',
      },
    ],
  },
  ISD: {
    setCode: 'ISD',
    setName: 'Innistrad',
    archetypes: [
      {
        name: 'Spirits',
        colors: ['W', 'U'],
        keyCard: 'Midnight Haunting',
        description: 'Flood the skies with Spirit fliers and tokens from Midnight Haunting, Chapel Geist and Voiceless Spirit, and hold the ground with cheap Humans. An evasive tempo deck that races in the air while the ground stalls.',
        creatureTypes: ['Spirit'],
      },
      {
        name: 'Zombies',
        colors: ['U', 'B'],
        keyCard: 'Stitched Drake',
        description: 'Mill yourself to feed skaabs like Stitched Drake and Makeshift Mauler, then grind with Diregraf Ghoul, Ghoulraiser and Moan of the Unhallowed. A graveyard value deck whose Zombies keep coming back.',
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Vampires',
        colors: ['B', 'R'],
        keyCard: 'Vampire Interloper',
        description: 'Curve out with evasive and growing Vampires like Vampire Interloper and Bloodcrazed Neonate, and clear blockers with Dead Weight, Victim of Night and Brimstone Volley. An aggressive deck that wins before the opponent stabilises.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Werewolves',
        colors: ['R', 'G'],
        keyCard: 'Ulvenwald Mystics',
        description: 'Play Human Werewolves that transform when a turn passes with no spells cast, and back them with Moonmist and Full Moon\'s Rise. A stompy aggro deck that punishes the opponent for holding back.',
        creatureTypes: ['Werewolf', 'Wolf'],
      },
      {
        name: 'Travel Preparations',
        colors: ['G', 'W'],
        keyCard: 'Travel Preparations',
        description: 'Attack with a wide curve of cheap Humans and grow them twice with Travel Preparations and its flashback, then push through with Smite the Monstrous and combat tricks. A fast counters aggro deck, the set\'s best-known draft plan.',
        creatureTypes: ['Human'],
      },
      {
        name: 'Humans Sacrifice',
        colors: ['W', 'B'],
        keyCard: 'Doomed Traveler',
        description: 'Play Doomed Traveler, Unruly Mob and Village Bell-Ringer, trade creatures freely and reward each death with morbid and Spirit tokens. A go-wide attrition deck that wins through the air once the ground is clogged.',
      },
      {
        name: 'Burning Vengeance',
        colors: ['U', 'R'],
        keyCard: 'Burning Vengeance',
        description: 'Draw and loot with Think Twice and Desperate Ravings, then flash back Geistflame, Silent Departure and their kin so Burning Vengeance shoots something each time. A spells-control deck that turns every card into two.',
      },
      {
        name: 'Spider Spawning',
        colors: ['B', 'G'],
        keyCard: 'Spider Spawning',
        description: 'Fill your graveyard with Mulch and creature trades, then make a wall of Spider tokens with Spider Spawning and cast it again with flashback. A self-mill deck that wins with Boneyard Wurm, Splinterfright and an endless web.',
      },
      {
        name: 'Humans Aggro',
        colors: ['R', 'W'],
        keyCard: 'Rally the Peasants',
        description: 'Swarm the board with cheap Human attackers, then alpha-strike with Rally the Peasants and flash it back for a second big turn. A fast go-wide aggro deck that ends the game before night falls.',
        creatureTypes: ['Human'],
      },
      {
        name: 'Self-Mill',
        colors: ['U', 'G'],
        keyCard: 'Armored Skaab',
        description: 'Mill yourself early with Armored Skaab and Dream Twist, flash back Think Twice and Dream Twist itself, and finish with big green bodies like Moldgraf Monstrosity and Grizzled Outcasts. A ramping value deck that treats the graveyard as a second hand.',
      },
    ],
  },
  DKA: {
    setCode: 'DKA',
    setName: 'Dark Ascension',
    archetypes: [
      {
        name: 'Spirits',
        colors: ['W', 'U'],
        keyCard: 'Drogskol Captain',
        description: 'Flood the skies with Spirit fliers and tokens, then pump and protect them with Drogskol Captain and its kin. An evasive tempo deck that races in the air while the ground stalls.',
        creatureTypes: ['Spirit'],
      },
      {
        name: 'Zombies',
        colors: ['U', 'B'],
        keyCard: 'Diregraf Captain',
        description: 'Mill yourself to fuel flashback and graveyard recursion, then field a Zombie army whose deaths drain the opponent. A grindy value deck that never runs out of bodies.',
        creatureTypes: ['Zombie'],
      },
      {
        name: 'Vampires',
        colors: ['B', 'R'],
        keyCard: 'Stromkirk Captain',
        description: 'Curve out with Vampires that hit hard, grow with +1/+1 counters and gain first strike from their captain. An aggressive deck backed by cheap removal to clear blockers.',
        creatureTypes: ['Vampire'],
      },
      {
        name: 'Werewolves',
        colors: ['R', 'G'],
        keyCard: 'Immerwolf',
        description: 'Play Human Werewolves that transform when a turn passes with no spells cast, and keep them flipped with Immerwolf. A stompy aggro deck that punishes the opponent for holding back.',
        creatureTypes: ['Werewolf', 'Wolf'],
      },
      {
        name: 'Humans',
        colors: ['G', 'W'],
        keyCard: 'Gather the Townsfolk',
        description: 'Build a wide board of Humans and tokens, then lean on fateful hour and team pumps when your life gets low. A go-wide midrange deck whose townsfolk outnumber the monsters.',
        creatureTypes: ['Human'],
      },
      {
        name: 'Tokens',
        colors: ['W', 'B'],
        keyCard: 'Lingering Souls',
        description: 'Make Spirit tokens twice from one card with flashback, then trade them off and drain with the rest. A go-wide attrition deck that wins through the air.',
      },
      {
        name: 'Flashback Spells',
        colors: ['U', 'R'],
        keyCard: 'Faithless Looting',
        description: 'Loot and mill to fill your graveyard, then cast instants and sorceries a second time with flashback. A tempo-control deck that turns every spell into two.',
      },
      {
        name: 'Undying',
        colors: ['B', 'G'],
        keyCard: 'Undying Evil',
        description: 'Play creatures with undying, sacrifice them for value and watch them come back bigger. A resilient midrange deck that grinds out every trade.',
      },
      {
        name: 'Aggro',
        colors: ['R', 'W'],
        keyCard: 'Hellrider',
        description: 'Swarm the board with cheap attackers and make every attack hurt with Hellrider and combat tricks. A fast aggro deck that ends the game before night falls.',
      },
      {
        name: 'Self-Mill',
        colors: ['G', 'U'],
        keyCard: 'Thought Scour',
        description: 'Mill yourself early to power up flashback and graveyard payoffs, then win with creatures that grow from the cards you binned. A ramping value deck that treats the graveyard as a second hand.',
      },
    ],
  },
  AVR: {
    setCode: 'AVR',
    setName: 'Avacyn Restored',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Wingcrafter',
        description: 'Take to the air with Seraph of Dawn, Voice of the Provinces, Moonlight Geist and Scrapskin Drake, and pair Wingcrafter with a ground body to give it flying. A tempo deck that races in the sky while Crippling Chill and Vanishment clear blockers.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: 'Mist Raven',
        description: 'Hold the board with Polluted Dead and Fettergeist, answer threats with Death Wind, Barter in Blood and Mist Raven, and win with fliers once the opponent runs out of creatures. A patient control deck that trades one for one and wins the long game.',
      },
      {
        name: 'Aggro',
        colors: ['B', 'R'],
        keyCard: 'Falkenrath Exterminator',
        description: 'Attack early with Heirs of Stromkirk, Bloodflow Connoisseur and Riot Ringleader, and clear blockers with Pillar of Flame, Bone Splinters and Death Wind. A fast deck that keeps the opponent on the back foot until Falkenrath Exterminator takes over.',
      },
      {
        name: 'Wolfir Soulbond',
        colors: ['R', 'G'],
        keyCard: 'Lightning Mauler',
        description: 'Pair Lightning Mauler and Hanweir Lancer with the biggest green bodies, like Wolfir Silverheart and Pathbreaker Wurm, so every attacker hits harder and arrives early. A stompy deck that wins combat on the ground.',
      },
      {
        name: 'Soulbond Counters',
        colors: ['G', 'W'],
        keyCard: 'Trusted Forcemage',
        description: 'Pair creatures with Trusted Forcemage, Nearheath Pilgrim and Spectral Gateguards, grow the team with Timberland Guide and Cathars\' Crusade, and outsize every blocker. A go-wide midrange deck where each new creature strengthens another.',
      },
      {
        name: 'Sacrifice Drain',
        colors: ['W', 'B'],
        keyCard: 'Blood Artist',
        description: 'Trade creatures freely while Blood Artist drains the opponent for each death, bring them back with undying from Butcher Ghoul and Evernight Shade or with Unhallowed Pact, and gain life off Seraph Sanctuary. A grindy deck that wins races by draining.',
      },
      {
        name: 'Miracle Spells',
        colors: ['U', 'R'],
        keyCard: 'Tandem Lookout',
        description: 'Draw extra cards with Tandem Lookout and Mad Prophet so miracles like Thunderous Wrath and Devastation Tide come off the top on the opponent\'s turn, and copy the best instant with Dual Casting. A tempo deck that wins with spells as much as creatures.',
      },
      {
        name: 'Undying Midrange',
        colors: ['B', 'G'],
        keyCard: 'Howlgeist',
        description: 'Play undying creatures like Howlgeist, Butcher Ghoul and Evernight Shade that come back stronger, stop fliers with Gloomwidow, and rebuy threats with Grave Exchange. A grindy midrange deck that gets two uses out of every creature.',
      },
      {
        name: 'Humans Aggro',
        colors: ['R', 'W'],
        keyCard: 'Kruin Striker',
        description: 'Curve out with Humans like Thraben Valiant, Fervent Cathar and Kruin Striker, grow the team with Banners Raised and Thatcher Revolt, and finish with Kessig Malcontents counting your Humans. A fast tribal deck that ends the game before the angels arrive.',
        creatureTypes: ['Human'],
      },
      {
        name: 'Soulbond Tempo',
        colors: ['G', 'U'],
        keyCard: 'Galvanic Alchemist',
        description: 'Pair Galvanic Alchemist, Elgaud Shieldmate and Wingcrafter with green beef like Wolfir Silverheart and Pathbreaker Wurm, stop fliers with Geist Trappers, and tap blockers with Crippling Chill. A value deck whose pairs are bigger than anything the opponent plays.',
      },
    ],
  },
  ROE: {
    setCode: 'ROE',
    setName: 'Rise of the Eldrazi',
    archetypes: [
      {
        name: 'Level Up Fliers',
        colors: ['W', 'U'],
        keyCard: 'Venerated Teacher',
        description: 'Invest spare mana into levelers like Student of Warfare and Lighthouse Chronologist, and let Venerated Teacher jump them ahead while fliers carry the damage. A tempo deck whose cheap creatures grow into the best threats on the board.',
      },
      {
        name: 'Rebound Control',
        colors: ['U', 'B'],
        keyCard: 'Recurring Insight',
        description: "Cast rebound spells like Recurring Insight, Virulent Swipe and Distortion Strike for two uses each, and trade removal for the opponent's threats until a big flier or Eldrazi takes over. A patient control deck that wins on card advantage.",
      },
      {
        name: 'Spawn Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Bloodthrone Vampire',
        description: "Make Eldrazi Spawn with Emrakul's Hatcher and Brood Birthing, then sacrifice them to Bloodthrone Vampire and other payoffs. An aggressive attrition deck that turns every Spawn into damage or mana.",
      },
      {
        name: 'Eldrazi Ramp',
        colors: ['R', 'G'],
        keyCard: "Kozilek's Predator",
        description: "Make Eldrazi Spawn and grow your mana with Kozilek's Predator, Nest Invader and Growth Spasm, then slam annihilator Eldrazi ahead of schedule. Red removal buys the turns the ramp needs.",
      },
      {
        name: 'Totem Armor Auras',
        colors: ['G', 'W'],
        keyCard: 'Kor Spiritdancer',
        description: 'Suit up a creature with umbras like Snake Umbra and Hyena Umbra so it shrugs off removal, and draw cards with Kor Spiritdancer. A midrange deck built around one hard-to-kill attacker.',
      },
      {
        name: 'Spells Tempo',
        colors: ['U', 'R'],
        keyCard: 'Kiln Fiend',
        description: 'Chain instants and sorceries to pump Kiln Fiend and charge up Surrakar Spellblade, with Staggershock and other rebound spells doing double duty. A tempo deck that clears blockers and swings for big chunks of damage.',
      },
      {
        name: 'Spawn Ramp',
        colors: ['B', 'G'],
        keyCard: 'Pawn of Ulamog',
        description: 'Trade creatures early and turn each death into Eldrazi Spawn with Pawn of Ulamog, add more with Corpsehatch, and use the extra mana to reach big Eldrazi. A grindy midrange deck that wins the long game.',
      },
    ],
  },
  '8ED': {
    setCode: '8ED',
    setName: 'Eighth Edition',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Wind Drake',
        description: 'Attack with Wind Drake, Razorfoot Griffin and Aven Flock while Horned Turtle and Standing Troops hold the ground. Angelic Page wins fights in the air.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: 'Dark Banishing',
        description: 'Kill creatures with Dark Banishing and Nekrataal, and stop the rest with Remove Soul and Mana Leak. Refill with Concentrate, then win with Air Elemental.',
      },
      {
        name: 'Aggro',
        colors: ['B', 'R'],
        keyCard: 'Severed Legion',
        description: 'Attack early with Goblin Raider, Spineless Thug and Severed Legion. Clear blockers with Volcanic Hammer and Vicious Hunger, then finish with Lava Axe.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Craw Wurm',
        description: 'Ramp with Rampant Growth and Wood Elves into Spined Wurm, Craw Wurm and Hulking Cyclops. Save Blaze for a flier or the last few points of damage.',
      },
      {
        name: 'Auras',
        colors: ['G', 'W'],
        keyCard: 'Yavimaya Enchantress',
        description: 'Yavimaya Enchantress grows with every enchantment in play, so even a Pacifism on their creature helps. Put Blanchwood Armor or Holy Strength on whatever gets through.',
      },
      {
        name: 'Evasion',
        colors: ['W', 'B'],
        keyCard: 'Dusk Imp',
        description: 'Get past blockers with Suntail Hawk, Diving Griffin, Dusk Imp and Severed Legion. Master Decoy taps their best creature, and Gravedigger brings back your best one.',
      },
      {
        name: 'Burn Tempo',
        colors: ['U', 'R'],
        keyCard: 'Anaba Shaman',
        description: 'Pick off small creatures with Anaba Shaman and Orcish Artillery, and bounce the big ones with Unsummon and Boomerang. Put Curiosity on Phantom Warrior to draw a card each turn.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Gravedigger',
        description: 'Trade your creatures early, then rebuy them with Gravedigger and Raise Dead. Zombify can put a dead Craw Wurm into play on turn four.',
      },
      {
        name: 'Weenie',
        colors: ['R', 'W'],
        keyCard: 'Balduvian Barbarians',
        description: 'Curve Glory Seeker into Balduvian Barbarians and Goblin Chariot. Use Pacifism, Shock and Volcanic Hammer on blockers before bigger creatures take over.',
      },
      {
        name: 'Ramp',
        colors: ['G', 'U'],
        keyCard: 'Fyndhorn Elder',
        description: 'Block with Vine Trellis while Fyndhorn Elder makes extra mana. Then land Air Elemental or Craw Wurm early, or take their best permanent with Confiscate.',
      },
    ],
  },
  '10E': {
    setCode: '10E',
    setName: 'Tenth Edition',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Skyhunter Patrol',
        description: 'Take to the air with Suntail Hawk, Wild Griffin, Aven Cloudchaser, Skyhunter Patrol and Snapping Drake, lend more creatures wings with Sky Weaver, and keep ground attackers out of the way with Pacifism and Twitch. A tempo deck that races in the sky while the ground stays stalled.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: 'Terror',
        description: 'Answer threats with Terror, Assassinate, Deathmark, Remove Soul and Cancel, refill with Tidings and Counsel of the Soratami, and finish with Consume Spirit or Air Elemental. A patient control deck that wins once the opponent runs out of threats.',
      },
      {
        name: 'Aggro',
        colors: ['B', 'R'],
        keyCard: 'Incinerate',
        description: 'Attack early with Raging Goblin, Goblin Piker, Viashino Runner, Vampire Bats and Severed Legion, clear blockers with Shock, Incinerate and Terror, and Threaten a blocker into Nantuko Husk before Lava Axe finishes the job. A fast deck that keeps the opponent on the back foot.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Enormous Baloth',
        description: 'Ramp with Llanowar Elves, Rampant Growth and Civic Wayfinder into Craw Wurm, Spined Wurm, Earth Elemental and Enormous Baloth, and burn away blockers with Incinerate and Blaze. A stompy midrange deck that wins on the ground.',
      },
      {
        name: 'Auras',
        colors: ['G', 'W'],
        keyCard: 'Blanchwood Armor',
        description: 'Draw cards off Yavimaya Enchantress while you stack Blanchwood Armor, Holy Strength, Treetop Bracers and Serra\'s Embrace on a sturdy creature, then push the team through with Overrun. A midrange deck that bets on one huge attacker at a time.',
      },
      {
        name: 'Burn Tempo',
        colors: ['U', 'R'],
        keyCard: 'Prodigal Pyromancer',
        description: 'Ping with Prodigal Pyromancer and Orcish Artillery, burn with Shock and Incinerate, and buy time with Unsummon, Boomerang and Flashfreeze while Arcane Teachings turns any creature into a pinger. A tempo deck that wins with spells as much as creatures.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Gravedigger',
        description: 'Trade creatures freely with Festering Goblin, Giant Spider and Rootwalla, sacrifice them to Nantuko Husk, then get them back with Gravedigger, Recover and Recollect. A grindy midrange deck that gets two uses out of every creature.',
      },
    ],
  },
  M10: {
    setCode: 'M10',
    setName: 'Magic 2010',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Snapping Drake',
        description: 'Take to the air with Stormfront Pegasus, Griffin Sentinel, Snapping Drake, Wind Drake and Serra Angel, and keep ground attackers out of the way with Pacifism, Ice Cage and Sleep. A tempo deck that races in the sky while the ground stays stalled.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: 'Doom Blade',
        description: 'Answer threats with Doom Blade, Assassinate, Deathmark, Essence Scatter and Mind Control, refill with Sign in Blood and Divination, and finish with Consume Spirit or Air Elemental. A patient control deck that wins once the opponent runs out of threats.',
      },
      {
        name: 'Aggro',
        colors: ['B', 'R'],
        keyCard: 'Lightning Bolt',
        description: 'Attack early with Child of Night, Goblin Piker, Raging Goblin and Vampire Aristocrat, and clear blockers with Lightning Bolt, Doom Blade and Seismic Strike before Lava Axe finishes the job. A fast deck that keeps the opponent on the back foot.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Enormous Baloth',
        description: 'Ramp with Llanowar Elves, Borderland Ranger and Rampant Growth into Craw Wurm, Stampeding Rhino and Enormous Baloth, and burn away blockers with Lightning Bolt and Fireball. A stompy midrange deck that wins on the ground.',
      },
      {
        name: 'Go Wide',
        colors: ['G', 'W'],
        keyCard: 'Overrun',
        description: 'Fill the board with efficient bodies like Silvercoat Lion, Elite Vanguard, Centaur Courser and Runeclaw Bear, then push the whole team through with Glorious Charge or Overrun. A go-wide deck whose crowd of creatures outnumbers every blocker.',
      },
      {
        name: 'Burn Tempo',
        colors: ['U', 'R'],
        keyCard: 'Prodigal Pyromancer',
        description: 'Ping with Prodigal Pyromancer and Sparkmage Apprentice, burn with Lightning Bolt and Fireball, and stall with Wall of Frost and Unsummon while fliers chip in. A tempo deck that wins with spells as much as creatures.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Gravedigger',
        description: 'Trade creatures freely with Deadly Recluse, Giant Spider and Acidic Slime, then get them back with Gravedigger, Disentomb and Rise from the Grave. A grindy midrange deck that gets two uses out of every creature.',
      },
    ],
  },
  M11: {
    setCode: 'M11',
    setName: 'Magic 2011',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Assault Griffin',
        description: 'Take to the air with Wild Griffin, Assault Griffin, Cloud Crusader, Azure Drake and Serra Angel, and keep ground attackers out of the way with Pacifism and Sleep. A tempo deck that races in the sky while the ground stays stalled.',
      },
      {
        name: 'Mill Control',
        colors: ['U', 'B'],
        keyCard: 'Jace\'s Erasure',
        description: 'Turn every card you draw into a mill with Jace\'s Erasure, add Tome Scour and Traumatize, and survive with Doom Blade, Assassinate, Mana Leak and Gravedigger. A patient control deck that wins by emptying the opponent\'s library.',
      },
      {
        name: 'Aggro',
        colors: ['B', 'R'],
        keyCard: 'Bloodcrazed Goblin',
        description: 'Attack early with Bloodcrazed Goblin, Goblin Balloon Brigade, Bloodthrone Vampire and Child of Night, and clear blockers with Lightning Bolt, Doom Blade and Assassinate. A fast deck that keeps the opponent on the back foot.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Garruk\'s Packleader',
        description: 'Ramp with Llanowar Elves and Cultivate into Garruk\'s Packleader, Spined Wurm, Duskdale Wurm and Yavimaya Wurm, and burn away blockers with Lightning Bolt and Fireball. A stompy midrange deck that wins on the ground.',
      },
      {
        name: 'Auras Midrange',
        colors: ['G', 'W'],
        keyCard: 'Armored Ascension',
        description: 'Put Armored Ascension on sturdy bodies like Giant Spider and Garruk\'s Packleader, grow Ajani\'s Pridemate with lifegain, and remove a blocker with Pacifism. A midrange deck that bets on one big attacker at a time.',
      },
      {
        name: 'Burn Tempo',
        colors: ['U', 'R'],
        keyCard: 'Chandra\'s Spitfire',
        description: 'Ping with Prodigal Pyromancer and burn with Lightning Bolt and Fireball so Chandra\'s Spitfire swings in the air, and protect the lead with Mana Leak and Sleep. A tempo deck that wins with spells as much as creatures.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Gravedigger',
        description: 'Trade creatures freely with Giant Spider, Reassembling Skeleton and Acidic Slime, sacrifice them to Viscera Seer, then get them back with Gravedigger. A grindy midrange deck that gets two uses out of every creature.',
      },
    ],
  },
  M12: {
    setCode: 'M12',
    setName: 'Magic 2012',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Stormfront Pegasus',
        description: 'Take to the air with Stormfront Pegasus, Assault Griffin, Peregrine Griffin, Chasm Drake and Serra Angel, and keep ground attackers out of the way with Pacifism, Frost Breath and Ice Cage. A tempo deck that races in the sky while the ground stays stalled.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: 'Merfolk Looter',
        description: 'Filter draws with Merfolk Looter, answer threats with Doom Blade, Deathmark, Mind Control and Mana Leak, and finish with Consume Spirit or Sengir Vampire. A patient control deck that wins once the opponent runs out of threats.',
      },
      {
        name: 'Bloodthirst Aggro',
        colors: ['B', 'R'],
        keyCard: 'Bloodrage Vampire',
        description: 'Ping the opponent early with Goblin Fireslinger, Shock and evasive attackers like Duskhunter Bat, then cast bloodthirst creatures like Bloodrage Vampire, Gorehorn Minotaurs and Stormblood Berserker with their counters. A fast deck that punishes an opponent who can\'t block every early threat.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Garruk\'s Companion',
        description: 'Ramp with Llanowar Elves and Rampant Growth into Garruk\'s Companion, Bonebreaker Giant, Greater Basilisk and Carnage Wurm, and push the last points through with Titanic Growth or Fling. A stompy midrange deck that wins on the ground.',
      },
      {
        name: 'Hexproof Auras',
        colors: ['G', 'W'],
        keyCard: 'Gladecover Scout',
        description: 'Suit up a hard-to-answer creature like Gladecover Scout with Spirit Mantle, Divine Favor, Trollhide and Lure, and rebuy a lost Aura with Auramancer. An aggressive deck that bets on one creature at a time.',
      },
      {
        name: 'Illusion Tempo',
        colors: ['U', 'R'],
        keyCard: 'Phantasmal Bear',
        description: 'Deploy cheap, oversized Illusions like Phantasmal Bear and Phantasmal Image early, bounce blockers with Aether Adept and Unsummon, and burn the rest away with Shock, Incinerate and Chandra\'s Outrage. A tempo deck that wins before its fragile threats get targeted.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Gravedigger',
        description: 'Trade creatures freely with Giant Spider, Reassembling Skeleton and Acidic Slime, then get them back with Gravedigger, Disentomb and Reclaim. A grindy midrange deck that gets two uses out of every creature.',
      },
    ],
  },
  M13: {
    setCode: 'M13',
    setName: 'Magic 2013',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Battleflight Eagle',
        description: 'Take to the air with Battleflight Eagle, Griffin Protector, Welkin Tern, Wind Drake and Serra Angel, and clear the way with Pacifism and Sleep. A tempo deck that races in the sky while the ground stays stalled.',
      },
      {
        name: 'Exalted Knights',
        colors: ['W', 'B'],
        keyCard: 'Knight of Glory',
        description: 'Attack with one creature at a time and pump it with exalted from Knight of Glory, Knight of Infamy, Duty-Bound Dead, Servant of Nefarox and Sublime Archangel. A focused aggressive deck that turns a lone attacker into a big threat every turn.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: 'Augur of Bolas',
        description: 'Hold the ground with Augur of Bolas and Archaeomancer, answer threats with Murder, Essence Scatter and Ravenous Rats, and refill with Divination. A patient control deck that wins once the opponent runs out of threats.',
      },
      {
        name: 'Aggro',
        colors: ['B', 'R'],
        keyCard: 'Bloodthrone Vampire',
        description: 'Attack early with Bloodthrone Vampire, Torch Fiend and Bloodhunter Bat, clear blockers with Searing Spear and Murder, and make an attacker lethal with Mark of the Vampire. A fast deck that keeps the opponent on the back foot.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Duskdale Wurm',
        description: 'Ramp with Arbor Elf into big bodies like Duskdale Wurm and Vastwood Gorger, and push damage through with Titanic Growth, Flinthoof Boar and Bladetusk Boar. A stompy midrange deck that wins on the ground.',
      },
      {
        name: 'Exalted Auras',
        colors: ['G', 'W'],
        keyCard: 'Rancor',
        description: 'Build one big attacker with exalted from Aven Squire and Guardians of Akrasa, then stack Rancor and Titanic Growth on it while Sentinel Spider holds the ground. An aggressive deck that bets on one creature at a time.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Talrand\'s Invocation',
        description: 'Chain instants and sorceries like Searing Spear, Unsummon, Divination and Talrand\'s Invocation, and let Talrand, Sky Summoner turn each one into a Drake. A tempo deck that wins by spells as much as by creatures.',
      },
    ],
  },
  M14: {
    setCode: 'M14',
    setName: 'Magic 2014',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Charging Griffin',
        description: 'Take to the air with Charging Griffin, Seacoast Drake, Warden of Evos Isle and Windreader Sphinx, and stop ground attackers with Frost Breath and Claustrophobia. A tempo deck that races in the sky while the ground stays locked.',
      },
      {
        name: 'Mill Control',
        colors: ['U', 'B'],
        keyCard: 'Jace\'s Mindseeker',
        description: 'Trade off with Doom Blade, Essence Scatter and Dark Prophecy, mill with Tome Scour, Millstone and Jace\'s Mindseeker, and rebuy spells with Archaeomancer. A patient control deck that wins by decking the opponent or by outlasting them.',
      },
      {
        name: 'Steal and Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Barrage of Expendables',
        description: 'Borrow a blocker with Act of Treason, attack with it, then cash it in with Barrage of Expendables or Altar\'s Reap. An aggressive attrition deck that turns every expendable body into damage or cards.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Kalonian Tusker',
        description: 'Ramp with Elvish Mystic into oversized bodies like Kalonian Tusker, Woodborn Behemoth and Rumbling Baloth, then push damage through with Enlarge, Hunt the Weak and Ogre Battledriver. A stompy midrange deck that wins on the ground.',
      },
      {
        name: 'Go Wide',
        colors: ['G', 'W'],
        keyCard: 'Hive Stirrings',
        description: 'Flood the board with Hive Stirrings tokens, Ajani\'s Chosen cats and Primeval Bounty beasts, then pump the whole team with Path of Bravery and Fortify. A go-wide deck whose crowd of small bodies outnumbers every blocker.',
      },
      {
        name: 'Lifegain',
        colors: ['W', 'B'],
        keyCard: 'Soulmender',
        description: 'Gain life with Soulmender, Child of Night, the Staffs and lifelinkers, then turn it into damage with Sanguine Bond and Archangel of Thune. A durable midrange deck that outlasts aggression and drains the opponent out.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Young Pyromancer',
        description: 'Chain instants and sorceries like Shock, Divination and Opportunity to make Elemental tokens with Young Pyromancer, and recast a favourite instant every turn with Elite Arcanist. A tempo deck that wins by spells as much as by creatures.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Scavenging Ooze',
        description: 'Trade creatures freely with deathtouch blockers like Deadly Recluse, then rebuy them with Grim Return, Corpse Hauler and Rise of the Dark Realms while Scavenging Ooze eats the rest. A grindy midrange deck that gets two uses out of every creature.',
      },
      {
        name: 'Sliver Aggro',
        colors: ['R', 'W'],
        keyCard: 'Striking Sliver',
        description: 'Curve out with Slivers that share their abilities — Striking Sliver, Battle Sliver, Bonescythe Sliver and Steelform Sliver — so every new Sliver makes the whole team hit harder. A fast tribal deck that snowballs once two Slivers are down.',
        creatureTypes: ['Sliver'],
      },
      {
        name: 'Sliver Ramp',
        colors: ['G', 'U'],
        keyCard: 'Manaweft Sliver',
        description: 'Ramp with Manaweft Sliver and Elvish Mystic into Megantic Sliver, give the hive flying with Galerider Sliver and deathtouch with Predatory Sliver. A tribal midrange deck whose Slivers outgrow and outfly the opponent\'s blockers.',
        creatureTypes: ['Sliver'],
      },
    ],
  },
  M15: {
    setCode: 'M15',
    setName: 'Magic 2015',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Dauntless River Marshal',
        description: 'Take to the air with Razorfoot Griffin, Welkin Tern and Nimbus of the Isles, and tap down blockers with Frost Lynx and Dauntless River Marshal. A tempo deck that races in the sky while the ground stays locked.',
      },
      {
        name: 'Control',
        colors: ['U', 'B'],
        keyCard: 'Jorubai Murk Lurker',
        description: 'Trade off with Flesh to Dust, Ulcerate and counterspells, refill with Divination and Sign in Blood, and finish with fliers. A grindy control deck that wins once the opponent runs out of threats.',
      },
      {
        name: 'Intimidate Aggro',
        colors: ['B', 'R'],
        keyCard: 'Nightfire Giant',
        description: 'Attack early with intimidate creatures like Accursed Spirit and Krenko\'s Enforcer, clear blockers with burn and -X/-X removal, and finish with Lava Axe. A fast deck that keeps the opponent on the back foot.',
      },
      {
        name: 'Big Creatures',
        colors: ['R', 'G'],
        keyCard: 'Kird Chieftain',
        description: 'Ramp with Elvish Mystic into oversized bodies like Charging Rhino and Thundering Giant, then push damage through with Hammerhand, Hunt the Weak and trample. A stompy midrange deck that wins on the ground.',
      },
      {
        name: 'Convoke Tokens',
        colors: ['G', 'W'],
        keyCard: 'Sunblade Elf',
        description: 'Go wide with Raise the Alarm and other cheap creatures, then tap them to convoke out Triplicate Spirits, Siege Wurm and Seraph of the Masses early. A go-wide deck that turns a crowd of small bodies into big threats and team pumps.',
      },
      {
        name: 'Lifegain',
        colors: ['W', 'B'],
        keyCard: 'Ajani\'s Pridemate',
        description: 'Gain life with Soulmender, Tireless Missionaries, lifelinkers and the Staffs, and grow Ajani\'s Pridemate and Wall of Limbs every time. A durable midrange deck that outlasts aggression and grows its board.',
      },
      {
        name: 'Artifacts',
        colors: ['U', 'R'],
        keyCard: 'Ensoul Artifact',
        description: 'Fill the board with cheap artifacts like Ornithopter, Bronze Sable and Darksteel Citadel, then turn them on with Aeronaut Tinkerer and Scrapyard Mongrel or make one a 5/5 with Ensoul Artifact. An aggressive tempo deck built around artifact payoffs.',
      },
      {
        name: 'Graveyard Value',
        colors: ['B', 'G'],
        keyCard: 'Undergrowth Scavenger',
        description: 'Fill graveyards with Necromancer\'s Assistant and Satyr Wayfinder, then cash them in with Undergrowth Scavenger, Gravedigger and Restock. A grindy midrange deck that out-values the opponent with recursion and deathtouch blockers.',
      },
      {
        name: 'Auras',
        colors: ['R', 'W'],
        keyCard: 'Brood Keeper',
        description: 'Find Auras with Heliod\'s Pilgrim and Boonweaver Giant, suit up creatures with Marked by Honor, Hammerhand and Battle Mastery, and make Dragons with Brood Keeper. An aggressive deck that bets on one big attacker at a time.',
      },
      {
        name: 'Enters Value',
        colors: ['G', 'U'],
        keyCard: 'Roaring Primadox',
        description: 'Play creatures with enters-the-battlefield effects like Frost Lynx, Kapsho Kitefins and Shaman of Spring, then rebuy them with Roaring Primadox and Invasive Species. A value midrange deck that gets two uses out of every creature.',
      },
    ],
  },
  ORI: {
    setCode: 'ORI',
    setName: 'Magic Origins',
    archetypes: [
      {
        name: 'Fliers',
        colors: ['W', 'U'],
        keyCard: 'Thunderclap Wyvern',
        description: 'Take to the air with flying creatures and Thopter tokens, lord them up with Thunderclap Wyvern and hold the ground with defensive bodies. A tempo deck that wins races in the sky.',
      },
      {
        name: 'Spell Mastery Control',
        colors: ['U', 'B'],
        keyCard: 'Possessed Skaab',
        description: 'Trade off early with removal and card draw until two instants or sorceries in your graveyard switch on spell mastery, and rebuy your best spells and creatures with Possessed Skaab. A grindy control deck that out-values the opponent late.',
      },
      {
        name: 'Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Blazing Hellhound',
        description: 'Turn creatures that have done their job into damage with sacrifice outlets like Blazing Hellhound, backed by tokens and cheap removal. An aggressive deck that keeps pressure on while trading every body for value.',
      },
      {
        name: 'Lands Ramp',
        colors: ['R', 'G'],
        keyCard: 'Zendikar Incarnate',
        description: 'Ramp with mana creatures and land search into big green and red bodies, topped by Zendikar Incarnate, whose power is your land count. A stompy midrange deck that overpowers the ground.',
      },
      {
        name: 'Renown',
        colors: ['G', 'W'],
        keyCard: 'Citadel Castellan',
        description: 'Curve out with renown creatures and use combat tricks to push their damage through, so each one grows after it connects. A midrange attacking deck whose creatures outgrow the opponent\'s blockers.',
      },
      {
        name: 'Enchantments',
        colors: ['W', 'B'],
        keyCard: 'Blood-Cursed Knight',
        description: 'Play Auras and removal enchantments so payoffs like Blood-Cursed Knight get bigger and gain lifelink. A midrange deck that turns its removal into a stronger board.',
      },
      {
        name: 'Artifacts',
        colors: ['U', 'R'],
        keyCard: 'Reclusive Artificer',
        description: 'Build up artifacts and Thopter tokens, then turn your artifact count into damage and value with payoffs like Reclusive Artificer. A tempo deck that flies over blockers and burns what it can\'t fly past.',
      },
      {
        name: 'Elves',
        colors: ['B', 'G'],
        keyCard: 'Shaman of the Pack',
        description: 'Fill the board with Elves that ramp and pump each other, then make the opponent lose life for each Elf with Shaman of the Pack. A tribal midrange deck that pays off a wide board of Elves.',
        creatureTypes: ['Elf'],
      },
      {
        name: 'Aggro',
        colors: ['R', 'W'],
        keyCard: 'Iroas\'s Champion',
        description: 'Curve out with efficient attackers, renown and double strike, and use combat tricks and burn to clear blockers. A fast aggro deck that ends the game before the planeswalkers flip.',
      },
      {
        name: 'Flash Tempo',
        colors: ['G', 'U'],
        keyCard: 'Bounding Krasis',
        description: 'Hold up mana for flash creatures like Bounding Krasis that ambush attackers or tap a blocker, and grow a sturdy board on your own turn. A tempo midrange deck that wins on well-timed plays at instant speed.',
      },
    ],
  },
  BFZ: {
    setCode: 'BFZ',
    setName: 'Battle for Zendikar',
    archetypes: [
      {
        name: 'Awaken Control',
        colors: ['W', 'U'],
        keyCard: 'Roil Spout',
        description: 'Trade early with defensive creatures and removal, then cast awaken spells late for their bigger cost so each one also turns a land into a hasty threat. A controlling deck that wins once its lands start attacking.',
      },
      {
        name: 'Ingest Processors',
        colors: ['U', 'B'],
        keyCard: 'Ulamog\'s Nullifier',
        description: 'Exile the top of the opponent\'s library with ingest creatures and exile removal, then feed those cards to processors such as Ulamog\'s Nullifier for counterspells, card draw and removal. A tempo-control deck that turns the opponent\'s exile into value.',
      },
      {
        name: 'Colorless Aggro',
        colors: ['B', 'R'],
        keyCard: 'Forerunner of Slaughter',
        description: 'Curve out with devoid Eldrazi and grant them haste with Forerunner of Slaughter, backed by cheap removal. An aggressive deck that rewards keeping colorless creatures on the board.',
      },
      {
        name: 'Landfall',
        colors: ['R', 'G'],
        keyCard: 'Grove Rumbler',
        description: 'Play a land every turn to pump landfall creatures like Grove Rumbler, backed by burn that clears blockers. A stompy aggro deck whose attackers grow each turn.',
      },
      {
        name: 'Allies Go-Wide',
        colors: ['G', 'W'],
        keyCard: 'Grovetender Druids',
        description: 'Chain Allies so every rally trigger adds tokens and team pumps, and build a board that overwhelms blockers. A go-wide midrange deck that gets stronger with each Ally that enters.',
        creatureTypes: ['Ally'],
      },
      {
        name: 'Allies Drain',
        colors: ['W', 'B'],
        keyCard: 'Drana\'s Emissary',
        description: 'Back evasive Allies with rally triggers that drain the opponent and gain you life, and grind through removal with recursion. A midrange deck that wins races through steady life drain.',
        creatureTypes: ['Ally'],
      },
      {
        name: 'Devoid Spells',
        colors: ['U', 'R'],
        keyCard: 'Herald of Kozilek',
        description: 'Lower the cost of colorless spells with Herald of Kozilek and chain cheap devoid creatures, burn and bounce. A tempo deck that wins on efficient turns with more than one spell.',
      },
      {
        name: 'Eldrazi Scion Ramp',
        colors: ['B', 'G'],
        keyCard: 'Catacomb Sifter',
        description: 'Make Eldrazi Scions, sacrifice them to ramp into big Eldrazi, and grind with removal and value creatures. A ramp midrange deck that pays off its expendable tokens.',
      },
      {
        name: 'Allies Aggro',
        colors: ['R', 'W'],
        keyCard: 'Resolute Blademaster',
        description: 'Curve out with cheap Allies and turn each rally trigger into first strike, double strike, haste or menace on the attack. A fast aggro deck that ends the game in one big combat.',
        creatureTypes: ['Ally'],
      },
      {
        name: 'Converge Ramp',
        colors: ['G', 'U'],
        keyCard: 'Skyrider Elf',
        description: 'Ramp and fix with lands so converge cards like Skyrider Elf get bigger with each color of mana spent. A three- to five-color ramp deck that tops out on oversized threats.',
      },
    ],
  },
  OGW: {
    setCode: 'OGW',
    setName: 'Oath of the Gatewatch',
    archetypes: [
      {
        name: 'Fliers Tempo',
        colors: ['W', 'U'],
        keyCard: 'Reflector Mage',
        description: 'Fly over the ground with evasive creatures and reset the opponent\'s best blocker with bounce like Reflector Mage. A tempo deck that wins races in the air.',
      },
      {
        name: 'Colorless Control',
        colors: ['U', 'B'],
        keyCard: 'Mindmelter',
        description: 'Play devoid Eldrazi and colorless mana sources such as Wastes to power {C} costs, then grind the opponent out with removal and evasive threats. A controlling deck that rewards building around colorless mana.',
      },
      {
        name: 'Devoid Aggro',
        colors: ['B', 'R'],
        keyCard: 'Flayer Drone',
        description: 'Curve out with devoid creatures so every colorless body that enters drains the opponent through payoffs like Flayer Drone. An aggressive deck that turns a wide colorless board into reach.',
      },
      {
        name: 'Ramp and Stomp',
        colors: ['R', 'G'],
        keyCard: 'Relentless Hunter',
        description: "Ramp into big creatures and sink spare mana into pump abilities like Relentless Hunter's. A stompy midrange deck that overpowers the ground.",
      },
      {
        name: 'Support Counters',
        colors: ['G', 'W'],
        keyCard: 'Joraga Auxiliary',
        description: 'Spread +1/+1 counters across your team with support and grow a board that outclasses the opponent\'s creatures. A go-wide midrange deck that wins through bigger bodies.',
      },
      {
        name: 'Lifegain Drain',
        colors: ['W', 'B'],
        keyCard: 'Cliffhaven Vampire',
        description: 'Gain life in small chunks and turn each gain into lost life for the opponent with payoffs like Cliffhaven Vampire. A grindy deck that wins races by draining.',
      },
      {
        name: 'Surge Spells',
        colors: ['U', 'R'],
        keyCard: 'Stormchaser Mage',
        description: 'Cast two spells in a turn to pay surge costs and grow prowess creatures, chaining cheap instants into card draw and burn. A tempo deck that wins on its two-spell turns.',
      },
      {
        name: 'Graveyard Midrange',
        colors: ['B', 'G'],
        keyCard: 'Baloth Null',
        description: 'Trade creatures early, sacrifice Eldrazi Scions for value, then return the best ones from your graveyard. A grindy midrange deck that out-values the opponent in the long game.',
      },
      {
        name: 'Ally Equipment Aggro',
        colors: ['R', 'W'],
        keyCard: 'Weapons Trainer',
        description: 'Build a team of Allies that tap together for cohort effects, and suit them up with Equipment so the whole team hits harder. An aggressive go-wide deck that ends the game before the Eldrazi land.',
        creatureTypes: ['Ally'],
      },
      {
        name: 'Eldrazi Ramp',
        colors: ['G', 'U'],
        keyCard: 'Void Grafter',
        description: 'Ramp with Eldrazi Scions and colorless mana, protect your threats with flash creatures, and cast big Eldrazi ahead of curve. A ramp deck that lands the largest threats on the board.',
      },
    ],
  },
  MOM: {
    setCode: 'MOM',
    setName: 'March of the Machine',
    archetypes: [
      {
        name: 'Knights',
        colors: ['W', 'U'],
        keyCard: 'Marshal of Zhalfir',
        description: 'Assemble a Knight army and back it with lords and tap effects that clear the way. A tempo deck that leans on evasive threats and well-timed interaction to keep the pressure on.',
        creatureTypes: ['Knight'],
      },
      {
        name: 'Spells Control',
        colors: ['U', 'B'],
        keyCard: 'Halo Forager',
        description: "Trade removal and card draw for the opponent's threats, then rebuy the best instants and sorceries from the graveyard. A patient control deck that wins the long game on card quality.",
      },
      {
        name: 'Sacrifice',
        colors: ['B', 'R'],
        keyCard: 'Stormclaw Rager',
        description: 'Sacrifice creatures and artifacts — especially Incubator and Phyrexian tokens — for cards, damage, and growing threats. An aggressive attrition deck that cashes in every expendable body.',
      },
      {
        name: 'Battle Aggro',
        colors: ['R', 'G'],
        keyCard: 'Rampaging Geoderm',
        description: 'Curve out with hasty, hard-hitting creatures and keep attacking, flipping battles along the way. A stompy aggro deck that rewards every combat step with extra damage and counters.',
      },
      {
        name: '+1/+1 Counters',
        colors: ['G', 'W'],
        keyCard: 'Botanical Brawler',
        description: 'Spread +1/+1 counters with backup and growth effects, then collect bonuses each time a new creature picks one up. A go-wide midrange deck whose team outsizes every blocker.',
      },
      {
        name: 'Phyrexian Incubate',
        colors: ['W', 'B'],
        keyCard: 'Sculpted Perfection',
        description: 'Incubate to build a board of Phyrexian artifact creatures, then pump the whole army with Phyrexian lords. A go-wide midrange deck that turns every Incubator into a threat.',
        creatureTypes: ['Phyrexian'],
      },
      {
        name: 'Convoke Spells',
        colors: ['U', 'R'],
        keyCard: 'Joyful Stormsculptor',
        description: 'Make cheap creatures and tokens, then tap them to convoke out spells ahead of schedule. Spell-cast payoffs ping the opponent and keep the board growing as the deck chains plays together.',
      },
      {
        name: 'Incubate Value',
        colors: ['B', 'G'],
        keyCard: 'Elvish Vatkeeper',
        description: 'Incubate large Phyrexians and choose the right moment to transform them, while removal and life gain hold the ground. A grindy midrange deck that wins with oversized artifact creatures.',
      },
      {
        name: 'Backup Aggro',
        colors: ['R', 'W'],
        keyCard: 'Mirror-Shield Hoplite',
        description: 'Curve out with backup creatures that hand their abilities and counters to your attackers. A fast aggro deck that makes each new creature strengthen the team already on the board.',
      },
      {
        name: 'Transform',
        colors: ['G', 'U'],
        keyCard: 'Mutagen Connoisseur',
        description: 'Flip double-faced creatures with Phyrexian mana and reward having transformed permanents in play. A value-ramp deck that converts its mana into bigger, evasive back faces.',
      },
    ],
  },
  WOE: {
    setCode: 'WOE',
    setName: 'Wilds of Eldraine',
    archetypes: [
      {
        name: 'Tap Tempo',
        colors: ['W', 'U'],
        keyCard: 'Sharae of Numbing Depths',
        description: 'Tap opposing creatures with spells and abilities, then collect bonuses for keeping them locked down. Flyers and tempo plays turn those openings into a fast clock.',
      },
      {
        name: 'Faeries',
        colors: ['U', 'B'],
        creatureTypes: ['Faerie'],
        keyCard: 'Obyra, Dreaming Duelist',
        description: 'Build an evasive Faerie army while disrupting the opponent at instant speed. Faerie payoffs reward playing a patient tempo game and attacking through the air.',
      },
      {
        name: 'Rats',
        colors: ['B', 'R'],
        creatureTypes: ['Rat'],
        keyCard: 'Totentanz, Swarm Piper',
        description: 'Create Rat tokens, sacrifice disposable creatures for value, and keep attacking. Go-wide payoffs turn the swarm into an aggressive engine with reach.',
      },
      {
        name: 'Ferocious Stompy',
        colors: ['R', 'G'],
        keyCard: 'Ruby, Daring Tracker',
        description: 'Accelerate into creatures with power four or greater and use them to unlock ferocious-style bonuses. The deck wins by curving efficient threats into overwhelming attacks.',
      },
      {
        name: 'Enchanted Creatures',
        colors: ['G', 'W'],
        keyCard: 'Syr Armont, the Redeemer',
        description: 'Use Roles, Auras, and other enchantments to upgrade creatures and trigger enchanted-creature payoffs. Build a board whose threats grow larger than ordinary combat can handle.',
      },
      {
        name: 'Bargain',
        colors: ['W', 'B'],
        keyCard: 'Neva, Stalked by Nightmares',
        description: 'Generate Roles, Food, and other expendable permanents, then bargain them away for upgraded spells. Recursion and attrition payoffs help the deck win longer games.',
      },
      {
        name: 'Spells',
        colors: ['U', 'R'],
        keyCard: 'Johann, Apprentice Sorcerer',
        description: 'Chain instants, sorceries, and Adventure spells to trigger spell-count payoffs. Cheap interaction and card selection keep the deck moving while its creatures turn every spell into pressure.',
      },
      {
        name: 'Food',
        colors: ['B', 'G'],
        keyCard: 'Greta, Sweettooth Scourge',
        description: 'Create Food tokens and convert them into cards, creatures, and drain effects. The deck can stabilize with life gain before grinding out the opponent with repeatable value.',
      },
      {
        name: 'Celebration Aggro',
        colors: ['R', 'W'],
        keyCard: 'Ash, Party Crasher',
        description: 'Put two or more permanents onto the battlefield each turn to enable celebration. Cheap creatures, Roles, and tokens produce explosive combat steps before slower decks can stabilize.',
      },
      {
        name: 'Big Spells',
        colors: ['G', 'U'],
        keyCard: 'Troyan, Gutsy Explorer',
        description: 'Ramp into spells with mana value five or greater and collect bonuses for casting them. Adventure cards provide early interaction before their expensive permanent halves become late-game threats.',
      },
    ],
  },
  LCI: {
    setCode: 'LCI',
    setName: 'The Lost Caverns of Ixalan',
    archetypes: [
      {
        name: 'Crafted Artifacts',
        colors: ['W', 'U'],
        keyCard: "Master's Guide-Mural",
        description: 'Build a controlling artifact engine, then craft expendable artifacts and creatures into powerful transformed threats. Flyers, lifelink, and efficient interaction buy time for the late game.',
      },
      {
        name: 'Descend Control',
        colors: ['U', 'B'],
        keyCard: 'Uchbenbak, the Great Mistake',
        description: 'Stock the graveyard with permanents to enable descend while removal and card selection slow the game down. Recursive threats and descend payoffs take over once the graveyard is full.',
      },
      {
        name: 'Descend Aggro',
        colors: ['B', 'R'],
        keyCard: 'Zoyowa Lava-Tongue',
        description: 'Put a permanent into your graveyard every turn to switch on aggressive descend payoffs. Sacrifice, mill, and disposable artifacts keep the pressure high and add reach.',
      },
      {
        name: 'Dinosaurs',
        colors: ['R', 'G'],
        creatureTypes: ['Dinosaur'],
        keyCard: 'Itzquinth, Firstborn of Gishath',
        description: "Ramp into oversized Dinosaurs and use efficient removal to clear their path. Explore and discover smooth the curve until the format's biggest creatures can dominate combat.",
      },
      {
        name: 'Modified Go-Wide',
        colors: ['G', 'W'],
        keyCard: 'Kutzil, Malamet Exemplar',
        description: 'Develop a wide board, then make creatures larger than their base power with counters, Equipment, and combat boosts. Team payoffs turn incremental growth into overwhelming attacks.',
      },
      {
        name: 'Vampire Sacrifice',
        colors: ['W', 'B'],
        creatureTypes: ['Vampire'],
        keyCard: 'Bartolomé del Presidio',
        description: 'Create expendable creatures and artifacts, sacrifice them for value, and drain the opponent through attrition. Vampire synergies and recursion make every trade work in your favor.',
      },
      {
        name: 'Pirate Artifacts',
        colors: ['U', 'R'],
        creatureTypes: ['Pirate'],
        keyCard: 'Captain Storm, Cosmium Raider',
        description: 'Attack with Pirates while artifacts, Treasure, and Map tokens fuel tempo and power boosts. Cheap artifacts keep the engine moving and turn evasive attackers into a fast clock.',
      },
      {
        name: 'Deep Descend',
        colors: ['B', 'G'],
        keyCard: 'Akawalli, the Seething Tower',
        description: 'Mill permanent cards aggressively to reach descend four and descend eight, then cash in graveyard size for oversized threats and recursion. A patient midrange deck with a powerful late game.',
      },
      {
        name: 'Tap Midrange',
        colors: ['R', 'W'],
        keyCard: 'Anim Pakal, Thousandth Moon',
        description: 'Tap creatures and artifacts for value before sending them into combat. Token makers and tap payoffs build a broad board that can pivot from setup to a decisive attack.',
      },
      {
        name: 'Merfolk Explore',
        colors: ['G', 'U'],
        creatureTypes: ['Merfolk'],
        keyCard: 'Nicanzil, Current Conductor',
        description: 'Explore repeatedly to improve draws and grow a board of Merfolk with +1/+1 counters. Card selection, tempo, and counter synergies make the deck increasingly difficult to contain.',
      },
    ],
  },
  SPM: {
    setCode: 'SPM',
    setName: "Marvel's Spider-Man",
    archetypes: [
      {
        name: 'Modified Heroes',
        colors: ['W', 'U'],
        creatureTypes: ['Hero'],
        keyCard: 'Sun-Spider, Nimble Webber',
        keyCardSet: 'spm',
        description: 'Suit up Heroes with Auras, Equipment, and +1/+1 counters, then cash in every modified creature that connects for cards. An evasive tempo deck where each upgrade makes the next attack hurt more.',
      },
      {
        name: 'Villains',
        colors: ['U', 'B'],
        creatureTypes: ['Villain'],
        keyCard: 'Prowler, Clawed Thief',
        keyCardSet: 'spm',
        description: 'Assemble a crew of Villains that reward each other for entering and attacking, while connive and graveyard recursion smooth out the draws. A grindy flying-and-menace deck that outvalues the opponent.',
      },
      {
        name: 'Mayhem Discard',
        colors: ['B', 'R'],
        keyCard: 'Scarlet Spider, Kaine',
        keyCardSet: 'spm',
        description: 'Discard cards on purpose to fuel payoffs, then cast mayhem cards back from the graveyard the same turn. An aggressive attrition deck that turns every rummage into extra threats.',
      },
      {
        name: 'Big Spells',
        colors: ['R', 'G'],
        keyCard: 'Rhino, Barreling Brute',
        keyCardSet: 'spm',
        description: 'Ramp into spells with mana value 4 or greater and reward casting them with card draw, trample, and fights. A stompy midrange deck whose top end outsizes every blocker.',
      },
      {
        name: 'Go-Wide Counters',
        colors: ['G', 'W'],
        creatureTypes: ['Hero'],
        keyCard: 'Spider-Man India',
        keyCardSet: 'spm',
        description: 'Flood the board with Heroes and Citizen tokens, then spread +1/+1 counters across the team with each creature you cast. A go-wide aggro deck that grows into an overwhelming army.',
      },
    ],
  },
  OM1: {
    setCode: 'OM1',
    setName: 'Through the Omenpaths',
    archetypes: [
      {
        name: 'Modified Heroes',
        colors: ['W', 'U'],
        creatureTypes: ['Hero'],
        keyCard: 'Sun-Spider, Nimble Webber',
        keyCardSet: 'om1',
        description: 'Suit up Heroes with Auras, Equipment, and +1/+1 counters, then cash in every modified creature that connects for cards. An evasive tempo deck where each upgrade makes the next attack hurt more.',
      },
      {
        name: 'Villains',
        colors: ['U', 'B'],
        creatureTypes: ['Villain'],
        keyCard: 'Prowler, Clawed Thief',
        keyCardSet: 'om1',
        description: 'Assemble a crew of Villains that reward each other for entering and attacking, while connive and graveyard recursion smooth out the draws. A grindy flying-and-menace deck that outvalues the opponent.',
      },
      {
        name: 'Mayhem Discard',
        colors: ['B', 'R'],
        keyCard: 'Scarlet Spider, Kaine',
        keyCardSet: 'om1',
        description: 'Discard cards on purpose to fuel payoffs, then cast mayhem cards back from the graveyard the same turn. An aggressive attrition deck that turns every rummage into extra threats.',
      },
      {
        name: 'Big Spells',
        colors: ['R', 'G'],
        keyCard: 'Rhino, Barreling Brute',
        keyCardSet: 'om1',
        description: 'Ramp into spells with mana value 4 or greater and reward casting them with card draw, trample, and fights. A stompy midrange deck whose top end outsizes every blocker.',
      },
      {
        name: 'Go-Wide Counters',
        colors: ['G', 'W'],
        creatureTypes: ['Hero'],
        keyCard: 'Spider-Man India',
        keyCardSet: 'om1',
        description: 'Flood the board with Heroes and Citizen tokens, then spread +1/+1 counters across the team with each creature you cast. A go-wide aggro deck that grows into an overwhelming army.',
      },
    ],
  },
  RTR: {
    setCode: 'RTR',
    setName: 'Return to Ravnica',
    archetypes: [
      {
        name: 'Azorius Detain',
        colors: ['W', 'U'],
        keyCard: 'New Prahv Guildmage',
        description: "Detain the opponent's best blockers and attackers while flyers and defensive creatures hold the ground. A tempo-control deck that buys time with detain and wins in the air.",
      },
      {
        name: 'Izzet Overload',
        colors: ['U', 'R'],
        keyCard: 'Nivix Guildmage',
        description: "Fill the deck with instants and sorceries, reward each one with spell-cast payoffs and cast overload spells late to sweep the opponent's side. A spells-matter tempo deck that wins with card quality and burn.",
      },
      {
        name: 'Rakdos Unleash',
        colors: ['B', 'R'],
        keyCard: 'Rix Maadi Guildmage',
        description: "Unleash creatures with +1/+1 counters and attack every turn, punishing the opponent's life total with drain and burn. A fast aggro deck that gives up blocking to hit harder.",
      },
      {
        name: 'Golgari Scavenge',
        colors: ['B', 'G'],
        keyCard: 'Korozda Guildmage',
        description: "Trade creatures freely, then scavenge them from the graveyard to grow the survivors with +1/+1 counters. A grindy midrange deck that keeps getting value from cards already spent.",
      },
      {
        name: 'Selesnya Populate',
        colors: ['G', 'W'],
        keyCard: 'Vitu-Ghazi Guildmage',
        description: "Make creature tokens, then populate to copy the best of them, then go wide and pump the team with anthems. A go-wide midrange deck whose army outgrows the opponent's blockers.",
      },
    ],
  },
  GTC: {
    setCode: 'GTC',
    setName: 'Gatecrash',
    archetypes: [
      {
        name: 'Boros Battalion',
        colors: ['R', 'W'],
        keyCard: 'Ordruun Veteran',
        description: "Curve out with cheap soldiers and attack with three or more creatures every turn so battalion triggers fire, backed by burn and combat tricks. An aggressive deck that wins before the opponent stabilises.",
      },
      {
        name: 'Dimir Cipher',
        colors: ['U', 'B'],
        keyCard: 'Call of the Nightwing',
        description: "Encode cipher spells on evasive creatures so every unblocked hit recasts them, while removal and milling grind the opponent down. A tempo-control deck that turns one flyer into a repeating engine.",
      },
      {
        name: 'Gruul Bloodrush',
        colors: ['R', 'G'],
        keyCard: 'Ghor-Clan Rampager',
        description: "Play big tramplers and discard bloodrush creatures straight from hand to pump attackers at instant speed. A stompy beatdown deck that never wastes a card on a bad block.",
      },
      {
        name: 'Orzhov Extort',
        colors: ['W', 'B'],
        keyCard: 'Vizkopa Confessor',
        description: "Extort on every spell drains the opponent a point at a time, while flyers, lifelink and removal hold the board. A grindy midrange deck that wins the long game on life totals.",
      },
      {
        name: 'Simic Evolve',
        colors: ['G', 'U'],
        keyCard: 'Elusive Krasis',
        description: "Cast creatures in rising size order so evolve keeps growing the team with +1/+1 counters, then cash those counters in for value. A midrange counters deck whose board outgrows the opponent's.",
      },
    ],
  },
  DGM: {
    setCode: 'DGM',
    setName: "Dragon's Maze",
    archetypes: [
      {
        name: 'Azorius Skies',
        colors: ['W', 'U'],
        keyCard: 'Ascended Lawmage',
        description: "Hold the ground with tappers and bounce, then win in the air with hexproof and vigilant flyers. A tempo-control deck that answers threats at instant speed while evasive creatures close the game.",
      },
      {
        name: 'Dimir Control',
        colors: ['U', 'B'],
        keyCard: 'Haunter of Nightveil',
        description: "Shrink the opponent's attackers, trade removal and bounce for their threats and grind with card draw. A patient control deck that wins once the opponent runs out of gas.",
      },
      {
        name: 'Rakdos Aggro',
        colors: ['B', 'R'],
        keyCard: 'Spike Jester',
        description: "Curve out with hasty and unleashed creatures, punish every block and burn out the last points of life. A fast aggro deck that keeps attacking whatever the board looks like.",
      },
      {
        name: 'Gruul Stompy',
        colors: ['R', 'G'],
        keyCard: 'Gruul War Chant',
        description: "Play the biggest creatures on the curve and give attackers menace and pump so blocks stop working. A beatdown deck that turns every combat step into heavy damage.",
      },
      {
        name: 'Selesnya Tokens',
        colors: ['G', 'W'],
        keyCard: 'Bronzebeak Moa',
        description: "Go wide with creature tokens and reward every creature that enters with bigger attacks. A go-wide midrange deck whose army outgrows the opponent's blockers.",
      },
      {
        name: 'Orzhov Drain',
        colors: ['W', 'B'],
        keyCard: 'Maw of the Obzedat',
        description: "Drain the opponent with life-loss and lifelink effects, then sacrifice spare creatures for a final team pump. A grindy midrange deck that wins the race on life totals.",
      },
      {
        name: 'Izzet Spells',
        colors: ['U', 'R'],
        keyCard: 'Fluxcharger',
        description: "Fill the deck with instants and sorceries, then reward every spell with flyers that swap power and toughness to hit hard and burn that deals the finishing damage. A spells-matter tempo deck that wins with card quality and reach.",
      },
      {
        name: 'Golgari Counters',
        colors: ['B', 'G'],
        keyCard: 'Korozda Gorgon',
        description: "Grow creatures with +1/+1 counters, then spend those counters to shrink and kill blockers while recursive threats come back from the graveyard. A grindy midrange deck built on attrition.",
      },
      {
        name: 'Boros Attackers',
        colors: ['R', 'W'],
        keyCard: 'Gleam of Battle',
        description: "Swarm the board with cheap creatures and attack every turn, growing each attacker and burning down the rest. An aggressive deck that rewards all-out attacks.",
      },
      {
        name: 'Simic Counters',
        colors: ['G', 'U'],
        keyCard: 'Bred for the Hunt',
        description: "Put +1/+1 counters on your creatures and draw a card each time one connects. A midrange counters deck that grows its creatures and refuels through combat.",
      },
    ],
  },
  TRK: {
    setCode: 'TRK',
    setName: 'Star Trek',
    archetypes: [
      {
        name: 'Spacecraft Tempo',
        colors: ['W', 'U'],
        keyCard: 'Hemmer, Fixing What Is Broken',
        description: 'Crew and station Spacecraft, then lock down blockers with tap and stun effects while your ships fly over. A tempo deck that protects its Spacecraft on your turn and loots each time its crew taps.',
      },
      {
        name: 'Dilemmas',
        colors: ['U', 'B'],
        keyCard: 'Seven of Nine',
        description: 'Play modal spells and abilities, drawing a card each time you face a dilemma, while surveil and evasive Androids pick at the opponent. A value-control deck that wins by out-choosing the opponent every turn.',
      },
      {
        name: 'Klingon Warriors',
        colors: ['B', 'R'],
        keyCard: "L'Rell, Fierce Visionary",
        description: 'Make hasty Klingon Warrior tokens each combat and sacrifice them, plus spare artifacts, for value before they leave. An aggressive attrition deck that keeps the pressure on and profits when its creatures die.',
        creatureTypes: ['Klingon'],
      },
      {
        name: 'Landfall',
        colors: ['R', 'G'],
        keyCard: 'Cleveland Booker, Empath',
        description: 'Play a land every turn and turn each one into Worm tokens, extra mana or cards, then pump the whole board for the last swing. A go-wide ramp deck that cashes in its land drops.',
      },
      {
        name: '+1/+1 Counters',
        colors: ['G', 'W'],
        keyCard: 'Phlox, Unorthodox Doctor',
        description: 'Spread +1/+1 counters across the team, then draw a card each time a creature with a counter connects. A midrange counters deck that grows its creatures turn by turn and refuels through combat.',
      },
      {
        name: 'Borg Collective',
        colors: ['W', 'B'],
        keyCard: 'Locutus, the One Who Speaks',
        description: 'Assemble an army of Borg artifact creatures, assimilate cards onto the battlefield and pump the collective with lords. A go-wide midrange deck that gains life and picks off blockers as it grows.',
        creatureTypes: ['Borg'],
      },
      {
        name: 'Noncreature Spells',
        colors: ['U', 'R'],
        keyCard: 'Gray and Adira, Forever Joined',
        description: 'Dig for instants, sorceries and artifacts, and reward each noncreature spell with token copies of your best creature. A spells-matter tempo deck that turns cheap tricks into surprise attackers.',
      },
      {
        name: 'Graveyard Exploration',
        colors: ['B', 'G'],
        keyCard: 'Vash, Freelance Archaeologist',
        description: 'Surveil cards into the graveyard, then return creatures from it, drawing a card whenever one leaves. A grindy recursion deck that wins the long game on card advantage.',
      },
      {
        name: 'Big Attacks',
        colors: ['R', 'W'],
        keyCard: 'Worf, Honor-Bound Warrior',
        description: 'Attack with creatures totalling 8 or more power to trigger bonuses like doubled power and extra cards. An aggressive midrange deck that goes big with its team and rewards every all-out attack.',
      },
      {
        name: 'Strange New Worlds',
        colors: ['G', 'U'],
        keyCard: 'The Traveler',
        description: 'Collect differently named lands, including Planet tokens, and untap permanents for extra value as you explore. A ramp deck whose threats grow with each new world you reach.',
      },
    ],
  },
}

/**
 * Resolves synergy data for the given set codes.
 * Falls back to a generic entry for unknown sets.
 */
function getSynergiesForSets(setCodes: readonly string[]): SetSynergies[] {
  return setCodes
    .map((code) => SET_SYNERGIES[code])
    .filter((s): s is SetSynergies => s != null)
}

/**
 * Returns all archetypes for the given set codes.
 */
export function getArchetypesForSets(setCodes: readonly string[]): Archetype[] {
  return getSynergiesForSets(setCodes).flatMap((s) => s.archetypes)
}

/**
 * Button that opens the set synergies overlay.
 * Renders nothing if no synergy data is available for the given sets.
 */
export function SetSynergiesButton({
  setCodes,
  style,
  onSelectArchetype,
  cardPool,
}: {
  setCodes: readonly string[]
  style?: React.CSSProperties
  onSelectArchetype?: (archetype: Archetype) => void
  cardPool?: readonly SealedCardInfo[]
}) {
  const [isOpen, setIsOpen] = useState(false)

  const synergies = useMemo(() => getSynergiesForSets(setCodes), [setCodes])

  if (synergies.length === 0) return null

  return (
    <>
      <button
        type="button"
        onClick={() => setIsOpen(true)}
        className={ls.button}
        style={style}
      >
        Archetypes
      </button>
      {isOpen && (
        <SetSynergiesOverlay
          synergies={synergies}
          onClose={() => setIsOpen(false)}
          {...(cardPool != null ? { cardPool } : {})}
          {...(onSelectArchetype != null ? { onSelectArchetype } : {})}
        />
      )}
    </>
  )
}

/**
 * Full-screen overlay showing set synergies/archetypes.
 */
function SetSynergiesOverlay({
  synergies,
  onClose,
  onSelectArchetype,
  cardPool,
}: {
  synergies: SetSynergies[]
  onClose: () => void
  onSelectArchetype?: (archetype: Archetype) => void
  cardPool?: readonly SealedCardInfo[]
}) {
  const [activeTab, setActiveTab] = useState(0)

  const activeSynergy = synergies[activeTab] ?? synergies[0]
  if (!activeSynergy) return null

  return (
    <div
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: 'rgba(0, 0, 0, 0.88)',
        zIndex: 1100,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: 24,
      }}
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose()
      }}
    >
      <div
        style={{
          backgroundColor: '#16161e',
          borderRadius: 12,
          border: '1px solid rgba(255, 255, 255, 0.08)',
          maxWidth: 680,
          width: '100%',
          maxHeight: '85vh',
          display: 'flex',
          flexDirection: 'column',
          boxShadow: '0 24px 64px rgba(0, 0, 0, 0.7), 0 0 0 1px rgba(255, 255, 255, 0.05)',
          overflow: 'hidden',
        }}
      >
        {/* Header */}
        <div
          style={{
            padding: '20px 24px 16px',
            borderBottom: '1px solid rgba(255, 255, 255, 0.06)',
            display: 'flex',
            alignItems: 'flex-start',
            justifyContent: 'space-between',
            flexShrink: 0,
          }}
        >
          <div>
            <h2
              style={{
                margin: 0,
                color: '#fff',
                fontSize: 22,
                fontWeight: 700,
                letterSpacing: '-0.01em',
              }}
            >
              Draft Archetypes
            </h2>
            <p
              style={{
                margin: '4px 0 0',
                color: 'rgba(255, 255, 255, 0.4)',
                fontSize: 13,
              }}
            >
              Synergies and strategies for this format
            </p>
          </div>
          <button
            onClick={onClose}
            style={{
              background: 'none',
              border: 'none',
              color: 'rgba(255, 255, 255, 0.4)',
              fontSize: 24,
              cursor: 'pointer',
              padding: '0 4px',
              lineHeight: 1,
              transition: 'color 0.15s',
            }}
            onMouseEnter={(e) => { e.currentTarget.style.color = '#fff' }}
            onMouseLeave={(e) => { e.currentTarget.style.color = 'rgba(255, 255, 255, 0.4)' }}
          >
            ×
          </button>
        </div>

        {/* Set Tabs (only if multiple sets) */}
        {synergies.length > 1 && (
          <div
            style={{
              display: 'flex',
              gap: 0,
              borderBottom: '1px solid rgba(255, 255, 255, 0.06)',
              flexShrink: 0,
              padding: '0 24px',
            }}
          >
            {synergies.map((s, i) => (
              <button
                key={s.setCode}
                onClick={() => setActiveTab(i)}
                style={{
                  padding: '10px 18px',
                  fontSize: 13,
                  fontWeight: 600,
                  color: i === activeTab ? '#fff' : 'rgba(255, 255, 255, 0.45)',
                  background: 'none',
                  border: 'none',
                  borderBottom: i === activeTab
                    ? '2px solid #f2b45c'
                    : '2px solid transparent',
                  cursor: 'pointer',
                  transition: 'color 0.15s, border-color 0.15s',
                  letterSpacing: '0.02em',
                }}
                onMouseEnter={(e) => {
                  if (i !== activeTab) e.currentTarget.style.color = 'rgba(255, 255, 255, 0.7)'
                }}
                onMouseLeave={(e) => {
                  if (i !== activeTab) e.currentTarget.style.color = 'rgba(255, 255, 255, 0.45)'
                }}
              >
                {s.setName}
              </button>
            ))}
          </div>
        )}

        {/* Archetype List */}
        <div
          style={{
            flex: 1,
            overflowY: 'auto',
            padding: '16px 24px 24px',
          }}
        >
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            {activeSynergy.archetypes.map((archetype) => (
              <ArchetypeCard
                key={archetype.name}
                archetype={archetype}
                clickable={onSelectArchetype != null}
                {...(cardPool != null ? { cardPool } : {})}
                onClick={() => {
                  if (onSelectArchetype) {
                    onSelectArchetype(archetype)
                    onClose()
                  }
                }}
              />
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

interface RarityCounts {
  readonly mythic: number
  readonly rare: number
  readonly uncommon: number
  readonly common: number
  readonly total: number
}

function getCardColors(card: SealedCardInfo): Set<string> {
  const cost = card.manaCost || ''
  const colors = new Set<string>()
  if (cost.includes('W')) colors.add('W')
  if (cost.includes('U')) colors.add('U')
  if (cost.includes('B')) colors.add('B')
  if (cost.includes('R')) colors.add('R')
  if (cost.includes('G')) colors.add('G')
  return colors
}

function isLand(card: SealedCardInfo): boolean {
  return card.typeLine.toLowerCase().includes('land')
}

/** Creature types whose plural isn't just "+s". */
const CREATURE_TYPE_PLURALS: Readonly<Record<string, string>> = {
  Ally: 'Allies', Elf: 'Elves', Fungus: 'Fungi', Hero: 'Heroes', Mercenary: 'Mercenaries', Mouse: 'Mice',
  Werewolf: 'Werewolves', Wolf: 'Wolves',
  Aurochs: 'Aurochs', Borg: 'Borg', Eldrazi: 'Eldrazi', Kithkin: 'Kithkin', Merfolk: 'Merfolk', Moonfolk: 'Moonfolk',
  Myr: 'Myr', Samurai: 'Samurai', Spacecraft: 'Spacecraft', Treefolk: 'Treefolk',
}

/** "1 Aurochs", "5 Aurochs", "3 Elves", "2 Goblins". */
export function creatureTypeCountLabel(type: string, count: number): string {
  return `${count} ${count === 1 ? type : CREATURE_TYPE_PLURALS[type] ?? `${type}s`}`
}

function getCreatureSubtypes(card: SealedCardInfo): string[] {
  const dashIndex = card.typeLine.indexOf('—')
  if (dashIndex === -1) return []
  return card.typeLine.substring(dashIndex + 1).trim().split(/\s+/)
}

function countCreatureTypes(
  cardPool: readonly SealedCardInfo[],
  creatureTypes: readonly string[],
): Map<string, number> {
  const counts = new Map<string, number>()
  for (const type of creatureTypes) {
    counts.set(type, 0)
  }
  for (const card of cardPool) {
    const subtypes = getCreatureSubtypes(card)
    for (const type of creatureTypes) {
      if (subtypes.includes(type)) {
        counts.set(type, (counts.get(type) ?? 0) + 1)
      }
    }
  }
  return counts
}

function cardMatchesArchetype(card: SealedCardInfo, archetypeColors: Set<string>): boolean {
  if (isLand(card)) return true
  const cardColors = getCardColors(card)
  if (cardColors.size === 0) return true // colorless
  for (const c of cardColors) {
    if (!archetypeColors.has(c)) return false
  }
  return true
}

function countRarities(cards: readonly SealedCardInfo[]): RarityCounts {
  let mythic = 0, rare = 0, uncommon = 0, common = 0
  for (const card of cards) {
    switch (card.rarity.toUpperCase()) {
      case 'MYTHIC': mythic++; break
      case 'RARE': rare++; break
      case 'UNCOMMON': uncommon++; break
      case 'COMMON': common++; break
    }
  }
  return { mythic, rare, uncommon, common, total: mythic + rare + uncommon + common }
}

function computeArchetypeRarities(
  cardPool: readonly SealedCardInfo[],
  archetype: Archetype,
): { onColor: RarityCounts; colorless: number; lands: number } {
  const archetypeColors = new Set(archetype.colors)
  const onColorCards: SealedCardInfo[] = []
  let colorless = 0
  let lands = 0

  for (const card of cardPool) {
    if (!cardMatchesArchetype(card, archetypeColors)) continue
    if (isLand(card)) {
      lands++
    } else if (getCardColors(card).size === 0) {
      colorless++
    } else {
      onColorCards.push(card)
    }
  }

  return { onColor: countRarities(onColorCards), colorless, lands }
}

const MANA_COLOR_STYLES: Record<string, { bg: string; border: string }> = {
  W: { bg: 'rgba(248, 246, 216, 0.08)', border: 'rgba(248, 246, 216, 0.15)' },
  U: { bg: 'rgba(14, 104, 171, 0.12)', border: 'rgba(14, 104, 171, 0.25)' },
  B: { bg: 'rgba(100, 80, 70, 0.12)', border: 'rgba(100, 80, 70, 0.25)' },
  R: { bg: 'rgba(211, 32, 42, 0.1)', border: 'rgba(211, 32, 42, 0.2)' },
  G: { bg: 'rgba(0, 115, 62, 0.1)', border: 'rgba(0, 115, 62, 0.2)' },
}

function getArchetypeBorderColor(colors: readonly string[]): string {
  if (colors.length === 1 && colors[0]) {
    return MANA_COLOR_STYLES[colors[0]]?.border ?? 'rgba(255, 255, 255, 0.06)'
  }
  if (colors.length >= 3) {
    return 'rgba(252, 186, 3, 0.2)' // gold for 3+ colors
  }
  return 'rgba(255, 255, 255, 0.08)'
}

/** Saturated identity colors for the fallback backdrop gradient. */
const COLOR_HEX: Record<string, string> = {
  W: '#d9d2a6',
  U: '#2f6fd0',
  B: '#4a4550',
  R: '#d6463f',
  G: '#2f9b50',
}

/**
 * A color-identity gradient used as the tile backdrop when no card art is
 * available (or the art crop fails to load). Mirrors the saved-deck banner look.
 */
export function getArchetypeGradient(colors: readonly string[]): string {
  if (colors.length === 0) return 'linear-gradient(135deg, #2c2c38, #17171f)'
  if (colors.length === 1 && colors[0]) {
    const c = COLOR_HEX[colors[0]] ?? '#555'
    return `linear-gradient(135deg, ${c} 0%, #16161e 92%)`
  }
  const stops = colors.map((c, i) => {
    const hex = COLOR_HEX[c] ?? '#555'
    const pct = Math.round((i / (colors.length - 1)) * 100)
    return `${hex} ${pct}%`
  })
  return `linear-gradient(135deg, ${stops.join(', ')})`
}

const RARITY_COLORS: Record<string, string> = {
  mythic: '#ff8b00',
  rare: '#ffd700',
  uncommon: '#c0c0c0',
  common: '#888888',
}

function RarityBadge({ label, count, color }: { label: string; count: number; color: string }) {
  if (count === 0) return null
  return (
    <span
      style={{
        fontSize: 11,
        fontWeight: 600,
        color,
        letterSpacing: '0.02em',
      }}
      title={label}
    >
      {count}{label[0]}
    </span>
  )
}

/**
 * A single archetype rendered as a polished, full-bleed banner: a representative
 * card's art crop as the backdrop, a scrim for legibility, and the name, color
 * pips, description, and (when a pool is supplied) rarity/creature-type counts
 * laid over it. Falls back to a color-identity gradient when no art is available.
 */
function ArchetypeCard({
  archetype,
  clickable,
  onClick,
  cardPool,
}: {
  archetype: Archetype
  clickable?: boolean
  onClick?: () => void
  cardPool?: readonly SealedCardInfo[]
}) {
  const [artFailed, setArtFailed] = useState(false)
  const [hovered, setHovered] = useState(false)

  // Prefer a direct CDN art crop derived from the key card's own image URL when that card
  // is in the supplied pool — it skips the rate-limited api.scryfall.com lookup + redirect.
  // Otherwise fall back to the by-name API lookup (the key card often isn't in the pool).
  const artUrl = useMemo(() => {
    if (!archetype.keyCard) return null
    const poolMatch = cardPool?.find((c) => c.name === archetype.keyCard)
    return getCdnArtCropUrl(poolMatch?.imageUri) ?? getScryfallArtCropUrl(archetype.keyCard, archetype.keyCardSet)
  }, [archetype.keyCard, archetype.keyCardSet, cardPool])
  const showArt = artUrl != null && !artFailed

  const rarities = useMemo(() => {
    if (!cardPool || cardPool.length === 0) return null
    return computeArchetypeRarities(cardPool, archetype)
  }, [cardPool, archetype])

  const creatureTypeCounts = useMemo(() => {
    if (!cardPool || cardPool.length === 0 || !archetype.creatureTypes || archetype.creatureTypes.length === 0) return null
    return countCreatureTypes(cardPool, archetype.creatureTypes)
  }, [cardPool, archetype])

  const borderColor = getArchetypeBorderColor(archetype.colors)

  return (
    <div
      onClick={clickable ? onClick : undefined}
      onMouseEnter={() => setHovered(true)}
      onMouseLeave={() => setHovered(false)}
      style={{
        position: 'relative',
        borderRadius: 10,
        overflow: 'hidden',
        minHeight: 148,
        border: `1px solid ${hovered && clickable ? 'rgba(242, 180, 92, 0.65)' : borderColor}`,
        boxShadow: hovered
          ? '0 12px 28px rgba(0, 0, 0, 0.55)'
          : '0 1px 3px rgba(0, 0, 0, 0.45)',
        cursor: clickable ? 'pointer' : 'default',
        transform: hovered && clickable ? 'translateY(-2px)' : 'none',
        transition: 'box-shadow 0.18s ease, border-color 0.18s ease, transform 0.18s ease',
        isolation: 'isolate',
      }}
    >
      {/* Backdrop: color-identity gradient, also the art fallback */}
      <div
        aria-hidden
        style={{ position: 'absolute', inset: 0, background: getArchetypeGradient(archetype.colors) }}
      />

      {/* Backdrop: representative card art crop */}
      {showArt && (
        <img
          src={artUrl}
          alt=""
          aria-hidden
          onError={() => setArtFailed(true)}
          style={{
            position: 'absolute',
            inset: 0,
            width: '100%',
            height: '100%',
            objectFit: 'cover',
            objectPosition: 'center 22%',
            transform: hovered ? 'scale(1.06)' : 'scale(1)',
            transition: 'transform 0.4s ease',
          }}
        />
      )}

      {/* Scrims: darken left (text) and bottom for legibility */}
      <div
        aria-hidden
        style={{
          position: 'absolute',
          inset: 0,
          background:
            'linear-gradient(90deg, rgba(10, 10, 15, 0.94) 0%, rgba(10, 10, 15, 0.85) 34%, rgba(10, 10, 15, 0.5) 66%, rgba(10, 10, 15, 0.22) 100%)',
        }}
      />
      <div
        aria-hidden
        style={{
          position: 'absolute',
          inset: 0,
          background: 'linear-gradient(0deg, rgba(10, 10, 15, 0.55) 0%, rgba(10, 10, 15, 0) 55%)',
        }}
      />

      {/* Content */}
      <div
        style={{
          position: 'relative',
          zIndex: 2,
          minHeight: 148,
          boxSizing: 'border-box',
          padding: '13px 16px',
          display: 'flex',
          flexDirection: 'column',
          gap: 7,
          justifyContent: 'center',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <div style={{ display: 'flex', gap: 3, filter: 'drop-shadow(0 1px 2px rgba(0, 0, 0, 0.85))' }}>
            {archetype.colors.map((c) => (
              <ManaSymbol key={c} symbol={c} size={16} />
            ))}
          </div>
          <span
            style={{
              fontSize: 15,
              fontWeight: 800,
              color: '#fff',
              textTransform: 'uppercase',
              letterSpacing: '0.04em',
              textShadow: '0 1px 3px rgba(0, 0, 0, 0.95)',
            }}
          >
            {archetype.name}
          </span>
          {creatureTypeCounts && (
            <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
              {[...creatureTypeCounts.entries()].map(([type, count]) => (
                <span
                  key={type}
                  style={{
                    fontSize: 11,
                    fontWeight: 600,
                    color: 'rgba(255, 255, 255, 0.8)',
                    backgroundColor: 'rgba(0, 0, 0, 0.5)',
                    padding: '1px 6px',
                    borderRadius: 4,
                    backdropFilter: 'blur(2px)',
                  }}
                  title={`${creatureTypeCountLabel(type, count)} in pool`}
                >
                  {creatureTypeCountLabel(type, count)}
                </span>
              ))}
            </div>
          )}
          {rarities && (
            <div
              style={{
                marginLeft: 'auto',
                display: 'flex',
                gap: 8,
                alignItems: 'center',
                backgroundColor: 'rgba(6, 6, 10, 0.62)',
                borderRadius: 6,
                padding: '2px 8px',
                backdropFilter: 'blur(3px)',
                textShadow: '0 1px 2px rgba(0, 0, 0, 0.95)',
              }}
            >
              <RarityBadge label="Mythic" count={rarities.onColor.mythic} color={RARITY_COLORS.mythic!} />
              <RarityBadge label="Rare" count={rarities.onColor.rare} color={RARITY_COLORS.rare!} />
              <RarityBadge label="Uncommon" count={rarities.onColor.uncommon} color={RARITY_COLORS.uncommon!} />
              <RarityBadge label="Common" count={rarities.onColor.common} color={RARITY_COLORS.common!} />
              {rarities.colorless > 0 && (
                <span style={{ fontSize: 11, fontWeight: 600, color: 'rgba(255,255,255,0.5)' }} title="Colorless">
                  {rarities.colorless}A
                </span>
              )}
              {rarities.lands > 0 && (
                <span style={{ fontSize: 11, fontWeight: 600, color: '#d2a878' }} title="Lands">
                  {rarities.lands}L
                </span>
              )}
              <span style={{ fontSize: 11, fontWeight: 500, color: 'rgba(255,255,255,0.55)', marginLeft: 2 }}>
                ({rarities.onColor.total + rarities.colorless + rarities.lands})
              </span>
            </div>
          )}
        </div>
        <p
          style={{
            margin: 0,
            maxWidth: '68%',
            color: 'rgba(255, 255, 255, 0.85)',
            fontSize: 13,
            lineHeight: 1.45,
            textShadow: '0 1px 3px rgba(0, 0, 0, 0.95)',
          }}
        >
          {archetype.description}
        </p>
      </div>
    </div>
  )
}
