package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DevotedCaretaker = card("Devoted Caretaker") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 2
    oracleText = "{W}, {T}: Target permanent you control gains protection from instant spells and from sorcery " +
        "spells until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(TargetFilter.PermanentYouControl)
        effect = Effects.GrantProtectionFromCardType(CardType.INSTANT, t, spellsOnly = true) then
            Effects.GrantProtectionFromCardType(CardType.SORCERY, t, spellsOnly = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Clyde Caldwell"
        flavorText = "Her eyes blaze with the strength of twenty shields. Every glance is a salvation."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d400b63-de3e-4805-a51d-c4c0dfbb7033.jpg?1783945279"
        ruling("2004-10-04", "The permanent affected by this ability can’t be targeted by instant and sorcery spells and (if it’s a creature) all damage from instant and sorcery spells will be prevented.")
    }
}
