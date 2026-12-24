package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SatyaAetherfluxGenius = card("Satya, Aetherflux Genius") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Artificer"
    power = 3
    toughness = 5
    oracleText = "Menace, haste\n" +
        "Whenever Satya attacks, create a tapped and attacking token that's a copy of up to one other " +
        "target nontoken creature you control. You get {E}{E} (two energy counters). At the beginning of " +
        "the next end step, sacrifice that token unless you pay an amount of {E} equal to its mana value."

    keywords(Keyword.MENACE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.youControl().nontoken()).other(), optional = true)
        effect = Effects.CreateTokenCopyOfTarget(t, tapped = true, attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES) then
            Effects.GetEnergy(2) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(CollectionSlot.CreatedTokens),
                effect = Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.MayPay(
                    cost = Effects.PayExactCounters(CounterType.ENERGY, DynamicAmounts.manaValueOf(EffectTarget.IterationEntity)),
                    then = Effects.Nothing,
                    otherwise = Effects.SacrificeTarget(EffectTarget.IterationEntity),
                )),
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Aaron Miller"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b964bbe-54cc-425c-9cc6-c877f82af7ba.jpg?1783911437"
        ruling("2024-06-07", "Energy counters aren't mana. They don't go away as steps, phases, and turns end, and effects that add mana \"of any type\" can't give you energy counters.")
        ruling("2024-06-07", "Some triggered abilities that state that you \"may pay\" a certain amount of {E} describe an effect that happens \"If you do.\" In that case, no player may take actions to try to stop the ability's effect after you make your choice. If the payment is followed by the phrase \"When you do,\" then you'll choose any targets for that reflexive triggered ability and put it on the stack before players can take actions.")
        ruling("2024-06-07", "Energy counters are a kind of counter that a player may have. They're not associated with any specific permanents.")
        ruling("2024-06-07", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the creature will also work.")
        ruling("2024-06-07", "You choose which player, planeswalker, or battle the token is attacking as you create the token. It doesn't need to be attacking the same player, planeswalker, or battle that Satya is attacking.")
        ruling("2024-06-07", "{E} is the energy symbol. It represents one energy counter.")
        ruling("2024-06-07", "If the copied creature is copying something else, then the token enters the battlefield as whatever that creature copied.")
        ruling("2024-06-07", "Keep track of how many energy counters each player has. Potential ways to track this include writing theme down on paper or using dice, but any method that is clear and mutually agreeable is fine. (At higher levels of tournament play, dice may not be allowed for tracking counters that players have.)")
        ruling("2024-06-07", "If an effect says you get one or more {E}, you get that many energy counters. To pay one or more {E}, you lose that many energy counters. You can't pay more energy counters than you have. Any effects that interact with counters a player gets, has, or loses can interact with energy counters.")
        ruling("2024-06-07", "If a spell or ability with one or more targets states that you \"may pay\" some amount of {E}, and each permanent that it targets has become an illegal target, the spell or ability won't resolve. You can't pay any {E} even if you want to.")
        ruling("2024-06-07", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2024-06-07", "Some triggered abilities state that you \"may pay\" a certain amount of {E}. You can't pay that amount multiple times to multiply the effect. You simply choose whether or not to pay that amount of {E} as the ability resolves.")
        ruling("2024-06-07", "Some spells and abilities that give you {E} may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't get any {E}.")
        ruling("2024-06-07", "The token copies exactly what was printed on the original card and nothing else (unless that creature is itself copying something else; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
    }
}
