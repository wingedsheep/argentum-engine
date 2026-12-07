package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayFromHandOf
import com.wingedsheep.sdk.scripting.PlayWithHandRevealed
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sen Triplets
 * {2}{W}{U}{B}
 * Legendary Artifact Creature — Human Wizard
 * 3/3
 * At the beginning of your upkeep, choose target opponent. This turn, that player can't cast spells
 * or activate abilities and plays with their hand revealed. You may play lands and cast spells from
 * that player's hand this turn.
 *
 * Every clause is a turn-long grant from a resolved ability, so it outlives Sen Triplets leaving
 * play. The activation ban and the hand reveal are granted onto the opponent (the holder is their
 * "you"); the play permission is granted to Sen Triplets' controller, naming the opponent's hand.
 */
val SenTriplets = card("Sen Triplets") {
    manaCost = "{2}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Artifact Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your upkeep, choose target opponent. This turn, that player can't " +
        "cast spells or activate abilities and plays with their hand revealed. You may play lands and " +
        "cast spells from that player's hand this turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val opponent = target(Targets.Opponent)
        effect = Effects.CantCastSpells(opponent) then
            Effects.GrantStaticAbility(PlayersCantActivateAbilities(affected = Player.You, anyZone = true), target = opponent) then
            Effects.GrantStaticAbility(PlayWithHandRevealed, target = opponent) then
            Effects.GrantStaticAbility(PlayFromHandOf(handOwner = opponent), target = EffectTarget.Controller)
        description = "At the beginning of your upkeep, choose target opponent. This turn, that player " +
            "can't cast spells or activate abilities and plays with their hand revealed. You may play " +
            "lands and cast spells from that player's hand this turn."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "109"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/418f8ecb-544b-430c-8ae9-61aaaf2dfba6.jpg?1783942417"
        ruling("2020-08-07", "The target opponent can't activate any abilities, including mana abilities.")
        ruling("2020-08-07", "Triggered abilities use the word \"when,\" \"whenever,\" or \"at.\" They're often written as \"[Trigger condition], [effect].\" Triggered abilities are unaffected by Sen Triplets.")
        ruling("2020-08-07", "Abilities that create replacement effects, such as a permanent entering the battlefield tapped or with counters on it, are unaffected by Sen Triplets. Abilities that apply \"as [this creature] enters the battlefield\" are also replacement effects and are unaffected.")
        ruling("2020-08-07", "You can't activate abilities of cards in the target opponent's hand.")
        ruling("2020-08-07", "Sen Triplets doesn't allow you to play more than one land during your turn or change when you may cast spells from the target opponent's hand.")
    }
}
