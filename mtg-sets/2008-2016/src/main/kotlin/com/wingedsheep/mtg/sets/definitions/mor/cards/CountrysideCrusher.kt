package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Countryside Crusher — MOR #89
 * {1}{R}{R} · Creature — Giant Warrior 3/3
 *
 * At the beginning of your upkeep, reveal the top card of your library. If it's a land card, put
 * it into your graveyard and repeat this process.
 * Whenever a land card is put into your graveyard from anywhere, put a +1/+1 counter on this
 * creature.
 *
 * The upkeep ability is a do-while loop ([Effects.RepeatWhile], Primal Surge's shape): each pass
 * reveals the top card, puts it into your graveyard only if it's a land, and repeats only while
 * this pass found a land. The first nonland card stays revealed on top; an empty library ends the
 * loop. The counter trigger is Skola Grovedancer's "land card into your graveyard from anywhere"
 * zone-change trigger; the triggers from the upkeep loop wait until it finishes resolving.
 */
val CountrysideCrusher = card("Countryside Crusher") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Warrior"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your upkeep, reveal the top card of your library. If it's a land " +
        "card, put it into your graveyard and repeat this process.\n" +
        "Whenever a land card is put into your graveyard from anywhere, put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.RepeatWhile(
            body = Effects.Pipeline(
                descriptionOverride = "Reveal the top card of your library. If it's a land card, put it " +
                    "into your graveyard."
            ) {
                val top = gather(CardSource.TopOfLibrary(1))
                reveal(top, fromZone = Zone.LIBRARY)
                // Named: the repeat condition reads it from outside the pipeline.
                val land = filter(top, GameObjectFilter.Land, name = "countrysideCrusherLand")
                toGraveyard(land)
            },
            // "…and repeat this process" — only while this pass revealed a land card.
            repeatCondition = RepeatCondition.WhileCondition(
                Conditions.CollectionContainsMatch("countrysideCrusherLand")
            )
        )
        description = "At the beginning of your upkeep, reveal the top card of your library. If it's a " +
            "land card, put it into your graveyard and repeat this process."
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.ownedByYou().nontoken()).changesZone(to = Zone.GRAVEYARD)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        description = "Whenever a land card is put into your graveyard from anywhere, put a +1/+1 counter " +
            "on this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8ca3f7a3-05e7-44c0-9e09-3f28378677c1.jpg?1783942787"
        ruling(
            "2008-04-01",
            "The first ability will keep putting cards from the top of your library into your graveyard " +
                "until you reveal a nonland card. That nonland card remains on top of your library."
        )
        ruling(
            "2008-04-01",
            "Each time you put a land card into your graveyard with the first ability, the second ability " +
                "will trigger. Those triggers wait to be put onto the stack until the first ability has " +
                "completely finished resolving."
        )
    }
}
