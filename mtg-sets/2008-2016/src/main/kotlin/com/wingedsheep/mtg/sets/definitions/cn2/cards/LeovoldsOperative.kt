package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity

val LeovoldsOperative = card("Leovold's Operative") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Rogue"
    power = 3
    toughness = 2
    oracleText = "Draft this card face up.\n" +
        "As you draft a card, you may draft an additional card from that booster pack. If you do, turn this card face down, then pass the next booster pack without drafting a card from it. (You may look at that booster pack.)"

    draftAbility = DraftAbility.LEOVOLDS_OPERATIVE

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d41deffe-766f-4a46-8552-73483adc0cfb.jpg?1783937346"
        ruling("2016-08-23", "You can turn more than one Leovold's Operative face down to draft additional cards from one booster pack. However, for each Leovold's Operative you turn face down, you will skip drafting a card from an additional future booster pack. For example, if you turn three Leovold's Operatives face down as you draft a card from a booster pack, you may draft three additional cards from that booster pack. You then won't draft a card from the next three booster packs you are passed (and/or open).")
    }
}
