package com.wingedsheep.mtg.sets.definitions.ncc.cards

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
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val OskarRubbishReclaimer = card("Oskar, Rubbish Reclaimer") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "This spell costs {1} less to cast for each different mana value among cards in your graveyard.\n" +
        "Whenever you discard a nonland card, you may cast it from your graveyard."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).distinctValues(CardNumericProperty.MANA_VALUE)))
        )
    }

    triggeredAbility {
        trigger = Triggers.you.discards(GameObjectFilter.Nonland)
        effect = Effects.Pipeline {
            val discarded = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
            run(Effects.CastFromCollection(filter(discarded, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Leonardo Santanna"
        flavorText = "\"So many fools think throwing something away is the same as disposing of it.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed87e25f-9dad-4858-92bc-e859fd2be2a4.jpg?1783923348"
        ruling("2022-04-29", "The mana value of a split card in the graveyard is the total mana value of both halves of that card. It does not have two mana values.")
        ruling("2022-04-29", "You may cast the spell immediately. You must pay all costs for a spell cast this way.")
        ruling("2022-04-29", "The mana value of a double-faced card in your graveyard is always the mana value of the front face.")
        ruling("2022-04-29", "X is 0 when determining the mana value of a card in your graveyard.")
        ruling("2022-04-29", "The mana value of a land card is 0.")
    }
}
