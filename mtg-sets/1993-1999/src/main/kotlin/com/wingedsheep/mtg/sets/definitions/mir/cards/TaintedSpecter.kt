package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TaintedSpecter = card("Tainted Specter") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Specter"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{1}{B}{B}, {T}: Target player discards a card unless they put a card from their hand on top of " +
        "their library. If that player discards a card this way, this creature deals 1 damage to each " +
        "creature and each player. Activate only as a sorcery."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}{B}"), Costs.Tap)
        timing = TimingRule.SorcerySpeed
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, player.asPlayer)
            val chosen = chooseUpTo(
                1, hand, chooser = Chooser.TargetPlayer,
                prompt = "Put a card on top of your library or choose none to discard a card"
            )
            ifNotEmpty(chosen) {
                toLibraryTop(chosen, player.asPlayer)
            } orElse {
                val card = chooseExactly(1, hand, chooser = Chooser.TargetPlayer, prompt = "Choose a card to discard")
                val discarded = moveTracked(
                    card, CardDestination.ToZone(Zone.GRAVEYARD, player.asPlayer), moveType = MoveType.Discard
                )
                ifNotEmpty(discarded) {
                    run(Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.DealDamage(1, EffectTarget.IterationEntity)))
                    run(Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller)))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74feb223-784a-4540-8a8e-6007d10a9505.jpg?1783947085"
        ruling("2009-02-01", "Tainted Specter used to have errata causing the card to be put into the graveyard without being discarded. The current wording returns it to being a discard, so it will trigger abilities appropriately.")
    }
}
