package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardOrder

val CalibratedBlast = card("Calibrated Blast") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Reveal cards from the top of your library until you reveal a nonland card. Put the revealed cards on the bottom of your library in a random order. When you reveal a nonland card this way, Calibrated Blast deals damage equal to that card's mana value to any target.\n" +
        "Flashback {3}{R}{R} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    keywordAbility(KeywordAbility.flashback("{3}{R}{R}"))

    spell {
        effect = Effects.Pipeline {
            val (nonland, revealed) = gatherUntilMatch(GameObjectFilter.Nonland)
            reveal(revealed)
            toLibraryBottom(revealed, order = CardOrder.Random)
            ifNotEmpty(nonland) {
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    val recipient = target(Targets.Any)
                    effect = Effects.DealDamage(DynamicAmounts.manaValueOf(nonland), recipient)
                })
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37962700-e4d9-419e-8972-d3fd955ff40e.jpg?1783926848"
        ruling("2021-06-18", "Calibrated Blast goes on the stack without a target. When you reveal a nonland card during its resolution, its reflexive triggered ability triggers and you pick a target to be dealt damage. You'll know the mana value of the revealed nonland card and how much damage will be dealt.")
        ruling("2021-06-18", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-06-18", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-06-18", "“Flashback [cost]” means “You may cast this card from your graveyard by paying [cost] rather than paying its mana cost” and “If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.”")
        ruling("2021-06-18", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-06-18", "The nonland card revealed this way ends up on the bottom of the library with the other cards.")
        ruling("2021-06-18", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
    }
}
