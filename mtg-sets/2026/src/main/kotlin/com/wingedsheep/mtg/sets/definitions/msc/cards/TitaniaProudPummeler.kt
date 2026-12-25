package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TitaniaProudPummeler = card("Titania, Proud Pummeler") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Villain"
    power = 3
    toughness = 3
    oracleText = "First strike\n" +
        "Melee (Whenever this creature attacks, it gets +1/+1 until end of turn for each opponent you " +
        "attacked this combat.)\n" +
        "Other creatures you control have melee."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.opponentsAttackedThisCombat(), DynamicAmounts.opponentsAttackedThisCombat(), EffectTarget.Self)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Effects.ModifyStats(DynamicAmounts.opponentsAttackedThisCombat(), DynamicAmounts.opponentsAttackedThisCombat(), EffectTarget.Self)
            ),
            filter = GroupFilter.OtherCreaturesYouControl
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Filipe Pagliuso"
        flavorText = "\"I do my best talking with my fists.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31255422-9afa-416c-90b2-62baf1d02cca.jpg?1783903279"
    }
}
