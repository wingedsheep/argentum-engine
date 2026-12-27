package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlashFoliage = card("Flash Foliage") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat after blockers are declared.\n" +
        "Create a 1/1 green Saproling creature token that's blocking target creature attacking you.\n" +
        "Draw a card."

    spell {
        castOnlyIf(Conditions.IsInStep(
            Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE, Step.END_COMBAT,
            yoursOnly = false
        ))
        val attacker = target(TargetFilter(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)))
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling")
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens,
            Effects.BecomeBlocking(EffectTarget.IterationEntity, attacker, entering = true)
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Ron Spears"
        flavorText = "\"This undemanding vegetation takes root in a mote of dust but grows incredibly quickly.\"\n—Simic research notes"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b71c63da-dfe3-475f-88d9-20008c01163a.jpg?1783943412"
        ruling("2013-09-20", "If a turn has multiple combat phases, this spell can be cast during any of them as long as it's after the beginning of that phase's Declare Blockers Step.")
        ruling("2006-05-01", "Putting a blocking creature onto the battlefield will trigger \"When this creature becomes blocked by a creature\" abilities. It may trigger \"When this creature becomes blocked\" abilities, but only if the creature the Saproling is blocking had not yet been blocked that combat.")
        ruling("2006-05-01", "The Saproling token is blocking the attacking creature, even if the block couldn't legally be declared (for example, if the attacking creature has flying, or is Vindictive Mob).")
        ruling("2006-05-01", "Flash Foliage can be cast only during an opponent's combat phase, after attackers have been declared. If it's cast after combat damage is dealt, the Saproling will enter blocking the attacking creature, but will neither deal combat damage to it nor be dealt combat damage by it.")
        ruling("2006-05-01", "The target creature can be blocked by other creatures.")
        ruling("2006-05-01", "Putting a blocking creature onto the battlefield doesn't trigger \"When this creature blocks\" abilities. It also won't check blocking restrictions, costs, or requirements.")
    }
}
