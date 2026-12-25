package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyLifeGain
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val BilboBirthdayCelebrant = card("Bilbo, Birthday Celebrant") {
    manaCost = "{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Halfling Rogue"
    power = 2
    toughness = 3
    oracleText = "If you would gain life, you gain that much life plus 1 instead.\n" +
        "{2}{W}{B}{G}, {T}, Exile Bilbo: Search your library for any number of creature cards, put them " +
        "onto the battlefield, then shuffle. Activate only if you have 111 or more life."

    replacementEffect(ModifyLifeGain(multiplier = 1, modifier = 1))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}{B}{G}"), Costs.Tap, Costs.ExileSelf)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Creature), search = true)
            val chosen = chooseAnyNumber(from = creatures, prompt = "Choose creature cards to put onto the battlefield")
            run(Effects.EmitLibrarySearched())
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary())
        }
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CompareAmounts(DynamicAmounts.lifeTotal(Player.You), ComparisonOperator.GTE, 111)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cf6c13b-d898-4066-b006-9a7fa896d55a.jpg?1783916022"
        ruling("2023-06-16", "In a Two-Headed Giant game, life gained by your teammate won't cause Bilbo, Birthday Celebrant's first ability to apply, even though it will cause your team's life total to increase.")
        ruling("2023-06-16", "Bilbo, Birthday Celebrant's first ability applies just once to each life-gaining event, no matter how much life is gained. If you gain an amount of life \"for each\" of something or \"equal to the number\" of something, that life is gained as one event and the ability of Bilbo, Birthday Celebrant applies only once.")
        ruling("2023-06-16", "Each creature with lifelink dealing combat damage causes a separate life-gaining event. For example, if two creatures you control with lifelink deal combat damage at the same time, Bilbo, Birthday Celebrant's first ability will apply to those two events separately. However, if a single creature you control with lifelink deals combat damage to multiple creatures, players, and/or planeswalkers at the same time (perhaps because it has trample or was blocked by more than one creature), the ability will apply only once.")
        ruling("2023-06-16", "If you somehow control two Bilbo, Birthday Celebrants and you would gain life, you gain that much life plus 2. A third Bilbo, Birthday Celebrant has you gain that much life plus 3, and so on.")
    }
}
