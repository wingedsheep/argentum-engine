package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CounterKindSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KathrilAspectWarper = card("Kathril, Aspect Warper") {
    manaCost = "{2}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Nightmare Insect"
    power = 3
    toughness = 3
    oracleText = "When Kathril enters, put a flying counter on any creature you control if a creature card in your " +
        "graveyard has flying. Repeat this process for first strike, double strike, deathtouch, hexproof, " +
        "indestructible, lifelink, menace, reach, trample, and vigilance. Then put a +1/+1 counter on " +
        "Kathril for each counter put on a creature this way."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            val keywords = listOf(
                Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE, Keyword.DEATHTOUCH,
                Keyword.HEXPROOF, Keyword.INDESTRUCTIBLE, Keyword.LIFELINK, Keyword.MENACE,
                Keyword.REACH, Keyword.TRAMPLE, Keyword.VIGILANCE,
            )
            val placed = collectForEachKeywordCounter(cards, keywords) {
                val recipients = gather(GroupFilter.AllCreaturesYouControl)
                val chosen = chooseExactly(
                    1, recipients,
                    prompt = "Choose a creature to receive a {counter} counter",
                    useTargetingUI = true,
                )
                runStoringCollection { placedAs ->
                    Effects.AddCountersOfChosenKind(
                        target = chosen.asTarget,
                        kindFrom = CounterKindSource.ITERATION,
                        storePlacementsAs = placedAs,
                    )
                }
            }
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, placed.count, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "10"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebc57f73-a517-463e-8d55-56aa996d091e.jpg?1783931231"
        ruling("2020-04-17", "Once Kathril's ability begins resolving, no player may take other actions until it's done and you've put +1/+1 counters on Kathril.")
        ruling("2020-04-17", "For each applicable keyword, the appropriate counter may be put on any creature you control, including Kathril. The counters don't need to all be put on the same creature.")
        ruling("2020-04-17", "You check once for each keyword. If you have two creature cards with flying in your graveyard, you put just one flying counter on a creature you control, not two.")
        ruling("2020-06-23", "If cards in your graveyard have multiple hexproof abilities (such as hexproof, hexproof from white, and hexproof from black), a counter of each variant kind will be put onto a creature.")
    }
}
