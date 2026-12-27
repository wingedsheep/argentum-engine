package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FangRokuSCompanion = card("Fang, Roku's Companion") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever Fang attacks, another target legendary creature you control gets +X/+0 until end of turn, " +
        "where X is Fang's power.\n" +
        "When Fang dies, if he wasn't a Spirit, return this card to the battlefield under your control. " +
        "He's a Spirit in addition to his other types."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.legendary().youControl()).other())
        effect = Effects.ModifyStats(DynamicAmounts.powerOf(EffectTarget.Self), DynamicAmounts.fixed(0), t)
    }

    triggeredAbility {
        trigger = Triggers.self.matching(GameObjectFilter.Any.notSubtype(Subtype.SPIRIT)).dies()
        effect = Effects.PutOntoBattlefieldFromGraveyard(
            EffectTarget.Self, underYourControl = true,
            entersWith = EntersWithCharacteristics(addedSubtypes = setOf(Subtype.SPIRIT))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Douzen"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1280d51a-f4a9-4021-b229-8d9af701318c.jpg?1783904821"
    }
}
