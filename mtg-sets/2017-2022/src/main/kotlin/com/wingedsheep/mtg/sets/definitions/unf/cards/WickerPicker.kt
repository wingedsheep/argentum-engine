package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantStickerKicker

val WickerPicker = card("Wicker Picker") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow Guest"
    power = 2
    toughness = 3
    oracleText = "Creature spells you cast have sticker kicker {1}. (You may pay an additional {1} as you cast a creature spell. If you do, you get {TK}, then you may put a sticker on it.)"

    staticAbility { ability = GrantStickerKicker }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "196"
        artist = "Igor Grechanyi"
        flavorText = "\"Unless you're quicker, I wouldn't snicker.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7db6e16-357c-4872-8b23-338953ffefb4.jpg?1783920529"
        ruling("2022-10-07", "If a creature spell has kicker or multikicker and another ability that checks if it was kicked (such as Bog Badger or Phyrexian Missionary), that ability is linked to its own printed kicker or multikicker ability and will apply only if you paid its own kicker or multikicker cost. Sticker kicker won't turn on those effects. However, sticker kicker will work with cards that care about other spells being kicked, such as Elfhame Druid or Verazol, the Split Current.")
        ruling("2022-10-07", "Sticker kicker is an optional additional cost that you may pay as you cast a creature spell.")
        ruling("2022-10-07", "Conversely, you can't use sticker kicker to change a spell's name to get around effects that prohibit that spell from being cast (such as Meddling Mage).")
        ruling("2022-10-07", "If you put a creature onto the battlefield without casting it, you can't sticker kick it.")
        ruling("2022-10-07", "If you sticker kick a creature spell, you get {TK} and may choose a sticker to put on the creature spell.")
        ruling("2022-10-07", "Each Wicker Picker only lets you pay the sticker kicker cost once per spell. If you control multiple Wicker Pickers, then you can pay {1} for each of them, gaining {TK} and a sticker each time.")
        ruling("2022-10-07", "If you cast a creature spell you don't own, you may still choose to sticker kick it. If you do, you'll get the ticket counter, even though you can't put a sticker on a card you don't own.")
        ruling("2022-10-07", "You get the ticket counter and the sticker is put on the creature spell just before it's considered cast. Any triggered abilities that trigger whenever you cast a spell with particular qualities will see the spell with the sticker applied.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
    }
}
