package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SickleDancer = card("Sickle Dancer") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature attacks, if your team controls another Warrior, this creature gets +1/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent.withSubtype(Subtype.WARRIOR).yourTeamControls().notSourceItself()).count(),
            ComparisonOperator.GT, 0
        )
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50"
        artist = "Steve Argyle"
        flavorText = "\"I lead, destruction follows.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c0c1f54-3868-4009-b0eb-de787cd7e5cc.jpg?1783934862"
        ruling("2018-06-08", "Whether your team controls another Warrior is checked as Sickle Dancer’s triggered ability triggers and again as it resolves. Once it gets +1/+1 this way, it won’t lose it, even if your team loses its other Warriors.")
    }
}
