package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BringerOfTheRedDawn = card("Bringer of the Red Dawn") {
    manaCost = "{7}{R}{R}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Bringer"
    power = 5
    toughness = 5
    oracleText = "You may pay {W}{U}{B}{R}{G} rather than pay this spell's mana cost.\n" +
        "Trample\n" +
        "At the beginning of your upkeep, you may untap target creature and gain control of it until end " +
        "of turn. That creature gains haste until end of turn."

    selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{W}{U}{B}{R}{G}"))

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.Untap(t) then Effects.GainControl(t, Duration.EndOfTurn),
            descriptionOverride = "Untap this creature and gain control of it until end of turn?"
        ) then Effects.GrantKeyword(Keyword.HASTE, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16a58bb1-4c4d-41f2-9c69-d3c3a8a8ab09.jpg?1783944396"
    }
}
