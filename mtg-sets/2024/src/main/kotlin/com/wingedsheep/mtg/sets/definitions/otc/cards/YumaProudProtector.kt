package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player

val YumaProudProtector = card("Yuma, Proud Protector") {
    manaCost = "{5}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Human Ranger"
    power = 6
    toughness = 6
    oracleText = "This spell costs {1} less to cast for each land card in your graveyard.\n" +
        "Whenever Yuma enters or attacks, you may sacrifice a land. If you do, draw a card.\n" +
        "Whenever a Desert card is put into your graveyard from anywhere, create a 4/2 green Plant Warrior " +
        "creature token with reach."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Land)))
        )
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.May(Effects.IfYouDo(Effects.SacrificeOwn(GameObjectFilter.Land), Effects.DrawCards(1), successCriterion = SuccessCriterion.PermanentsSacrificed))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.withSubtype(Subtype.DESERT).ownedByYou().nontoken()).changesZone(to = Zone.GRAVEYARD)
        effect = Effects.CreateToken(
            power = 4, toughness = 2, count = 1,
            creatureTypes = setOf("Plant", "Warrior"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.REACH),
            imageUri = "https://cards.scryfall.io/normal/front/e/8/e8d52626-dc94-4897-9c4a-3e1988fb5e11.jpg?1783911675"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18df72be-07d2-4412-b36d-a45119763db3.jpg?1783911971"
        ruling("2024-04-12", "Yuma must be on the battlefield for its last ability to trigger. If it is put into your graveyard at the same time as a Desert card you own, its ability won't trigger.")
    }
}
