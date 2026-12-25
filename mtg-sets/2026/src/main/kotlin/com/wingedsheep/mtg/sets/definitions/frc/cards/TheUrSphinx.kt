package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val TheUrSphinx = card("The Ur-Sphinx") {
    manaCost = "{6}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Sphinx Avatar"
    power = 10
    toughness = 10
    oracleText = "Eminence — As long as The Ur-Sphinx is in the command zone or on the battlefield, other Sphinx " +
        "spells you cast cost {1} less to cast.\n" +
        "Flying\n" +
        "Whenever one or more Sphinxes you control attack, each player mills that many cards. For each " +
        "player, you may cast a card that player milled this way without paying its mana cost."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withSubtype("Sphinx").notSourceItself()),
            modification = CostModification.ReduceGeneric(1)
        )
        activeZones = setOf(Zone.COMMAND, Zone.BATTLEFIELD)
    }

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.withSubtype("Sphinx"))
        effect = Effects.Pipeline {
            val attackers = storeNumber(DynamicAmounts.distinctEntitiesIn(CollectionSlot.TriggerCaptured))
            val milled = collectFrom(Player.Each) { mill(attackers.amount) }
            forEachPlayer(Player.Each) {
                val theirs = filter(milled, GameObjectFilter.Any.ownedByYou().currentlyIn(Zone.GRAVEYARD))
                castOneForFree(theirs, caster = Chooser.SourceController)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Alexandre Honoré"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9e9d9a8-86c2-4e58-b818-466247725259.jpg?1789644369"
        ruling("2026-08-21", "If a Sphinx you control enters attacking, it won't cause the Ur-Sphinx's last ability to trigger.")
        ruling("2026-08-21", "You cast the spells while The Ur-Sphinx's last ability is resolving and still on the stack. You can't wait to cast them later in the turn. Timing restrictions based on the cards' types are ignored. If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If a spell has any mandatory additional costs, you must pay those costs to cast that spell. If a spell has {X} in its mana cost, you must choose 0 as the value of X.")
    }
}
