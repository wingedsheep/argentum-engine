package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ShiftingShadow = card("Shifting Shadow") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has haste and \"At the beginning of your upkeep, destroy this creature. Reveal " +
        "cards from the top of your library until you reveal a creature card. Put that card onto the " +
        "battlefield and attach Shifting Shadow to it, then put all other cards revealed this way on the " +
        "bottom of your library in a random order.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.you.beginningOf(Step.UPKEEP)
                effect = Effects.Destroy(EffectTarget.Self) then Effects.Pipeline {
                    val (creature, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
                    reveal(revealed)
                    val entered = moveTracked(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
                    ifNotEmpty(entered) {
                        run(Effects.AttachTargetEquipmentToCreature(EffectTarget.GrantingSource, entered.asTarget))
                    }
                    toLibraryBottom(exclude(revealed, creature), order = CardOrder.Random)
                }
            },
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Christopher Burdett"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/925b26d3-ed73-4264-a5a9-b54d05760044.jpg?1783935942"
        ruling("2017-08-25", "If Shifting Shadow can't become attached to the creature you put onto the battlefield, most likely because that creature has protection from red, it becomes attached to nothing. It will be put into its owner's graveyard as a state-based action.")
        ruling("2017-08-25", "If you don't reveal a creature card this way, you'll just reveal and randomize your library and Shifting Shadow becomes attached to nothing. It will be put into its owner's graveyard as a state-based action.")
        ruling("2017-08-25", "If the enchanted creature can't be destroyed, most likely because that creature has indestructible, you'll still get a new creature and attach Shifting Shadow to the new creature.")
        ruling("2017-08-25", "If the Shifting Shadow leaves the battlefield after the triggered ability it grants has triggered but before it resolves, you'll destroy the creature it enchanted before it left the battlefield, then reveal cards and put a creature card onto the battlefield. Shifting Shadow won't become attached to it. The same is true if the enchanted creature leaves the battlefield rather than just Shifting Shadow, except that you won't destroy the creature it enchanted in that case.")
    }
}
