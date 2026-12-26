package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BodySnatcher = card("Body Snatcher") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Minion"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, exile it unless you discard a creature card.\n" +
        "When this creature dies, exile it and return target creature card from your graveyard to the " +
        "battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Discard(filter = GameObjectFilter.Creature),
            suffer = Effects.Exile(EffectTarget.Self)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Exile(EffectTarget.Self, fromZone = Zone.GRAVEYARD) then
            Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7d4c858-5a11-485d-a514-12a6d80459f0.jpg?1783946075"
        ruling("2022-12-08", "You choose whether to discard a card or not as the enters-the-battlefield ability resolves.")
        ruling("2022-12-08", "Although you can choose Body Snatcher itself as the target of its last ability, it will be exiled before it can be returned to the battlefield.")
    }
}
