package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val WitchHunt = card("Witch Hunt") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Players can't gain life.\n" +
        "At the beginning of your upkeep, this enchantment deals 4 damage to you.\n" +
        "At the beginning of your end step, target opponent chosen at random gains control of this " +
        "enchantment."

    replacementEffect(PreventLifeGain(appliesTo = EventPattern.LifeGainEvent(player = Player.Each)))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(4, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val opponent = target(TargetOpponent(chooser = TargetChooser.Random))
        effect = Effects.GiveControl(EffectTarget.Self, opponent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Karl Kopinski"
        flavorText = "The accusations spread like hungry flames."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1db6d2a4-183e-47ff-bebe-efefd4bcc4be.jpg?1783939664"
        ruling("2013-10-17", "Spells and abilities that would cause a player to gain life still resolve, but the life-gain part has no effect.")
        ruling("2013-10-17", "The target is chosen at random as you put the last ability on the stack. Players can respond to this ability knowing who the target is.")
        ruling("2013-10-17", "To choose a target at random, all possible legal targets must have an equal chance of being chosen. There are many ways to do this, including assigning each possible legal target a number and rolling a die.")
        ruling("2013-10-17", "Abilities that trigger whenever a player gains life can’t trigger and effects that would replace gaining life with another effect won’t apply because it’s impossible for players to gain life.")
        ruling("2013-10-17", "If an effect sets a player’s life total to a specific number and that number is higher than the player’s current life total, that part of the effect won’t do anything. (If the number is lower than the player’s current life total, the effect will work as normal.)")
        ruling("2013-10-17", "If you control Witch Hunt, you are not a legal target. If there are no legal targets available, the ability is removed from the stack and you retain control of Witch Hunt.")
    }
}
