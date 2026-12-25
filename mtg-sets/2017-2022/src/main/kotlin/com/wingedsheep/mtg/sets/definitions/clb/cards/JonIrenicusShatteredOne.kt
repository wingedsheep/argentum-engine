package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JonIrenicusShatteredOne = card("Jon Irenicus, Shattered One") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Elf Wizard"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your end step, target opponent gains control of up to one target creature you " +
        "control. Put two +1/+1 counters on it and tap it. It's goaded for the rest of the game and it " +
        "gains \"This creature can't be sacrificed.\" (It attacks each combat if able and attacks a player " +
        "other than you if able.)\n" +
        "Whenever a creature you own but don't control attacks, you draw a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        target(Targets.Opponent)
        val t = target(TargetFilter.CreatureYouControl, optional = true)
        effect = Effects.GiveControl(t, EffectTarget.PlayerRef(Player.TargetOpponent)) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t) then Effects.Tap(t) then Effects.GrantStaticAbility(Goaded(GroupFilter.source()), t, Duration.Permanent) then Effects.GrantKeyword(AbilityFlag.CANT_BE_SACRIFICED, t, Duration.Permanent)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByYou().youDontControl()).attacks()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "278"
        artist = "Igor Grechanyi"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfddb61e-986f-4557-819d-d6c0ca85c74a.jpg?1783922692"
        ruling("2022-06-10", "When Jon Irenicus's first ability resolves, the opponent will gain control of a creature and that creature will immediately gain “This creature can't be sacrificed” as part of the resolution of the ability. There is no window of opportunity for that player to sacrifice that creature before it gains the ability.")
        ruling("2022-06-10", "A token's owner is the player who created it.")
    }
}
