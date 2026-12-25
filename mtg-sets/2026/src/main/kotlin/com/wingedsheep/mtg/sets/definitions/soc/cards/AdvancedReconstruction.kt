package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AdvancedReconstruction = card("Advanced Reconstruction") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Class"
    oracleText = "(Gain the next level as a sorcery to add its ability.)\n" +
        "At the beginning of your first main phase, mill a card, then exile a card from your graveyard at " +
        "random. You may play the exiled card this turn.\n" +
        "{1}{R}: Level 2\n" +
        "Whenever one or more cards leave your graveyard, this Class deals 2 damage to each opponent.\n" +
        "{1}{R}: Level 3\n" +
        "Spells you cast from anywhere other than your hand cost {2} less to cast."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.Pipeline {
            mill(1)
            val card = chooseRandom(1, from = gather(Zone.GRAVEYARD))
            val exiled = moveTracked(card, CardDestination.ToZone(Zone.EXILE))
            run(Effects.GrantMayPlayFromExile(exiled))
        }
    }

    classLevel(2, "{1}{R}") {
        triggeredAbility {
            trigger = Triggers.oneOrMore(GameObjectFilter.Any).leaveYourGraveyard()
            effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent))
        }
    }

    classLevel(3, "{1}{R}") {
        staticAbility {
            ability = ModifySpellCost(
                target = SpellCostTarget.YouCastFromZones(Zone.entries.toSet() - Zone.HAND),
                modification = CostModification.ReduceGeneric(2)
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc912fec-827d-4deb-8430-79f5ea31ca9b.jpg?1783903856"
        ruling("2026-03-20", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as that of Advanced Reconstruction's level 3 ability). The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2026-03-20", "If multiple cards leave your graveyard at the same time, Advanced Reconstruction's level 2 ability will trigger only once.")
        ruling("2026-03-20", "You pay all costs and follow all timing rules for cards played this way. For example, if the exiled card is a land card, you may play it only during your main phase while the stack is empty and only if you have an available land play remaining.")
    }
}
