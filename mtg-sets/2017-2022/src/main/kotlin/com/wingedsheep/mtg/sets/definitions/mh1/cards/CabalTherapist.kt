package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CabalTherapist = card("Cabal Therapist") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 1
    toughness = 1
    oracleText = "Menace\n" +
        "At the beginning of your first main phase, you may sacrifice a creature. When you do, choose a nonland card name, then target player reveals their hand and discards all cards with that name."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeOwn(GameObjectFilter.Creature),
            optional = true
        ) {
            val player = target(Targets.Player)
            effect = Effects.Pipeline {
                val name = chooseCardName(pool = CardNamePool.NONLAND)
                val hand = gather(Zone.HAND, player.asPlayer)
                reveal(hand)
                val matches = selectAll(from = hand, filter = GameObjectFilter.Any.namedFromVariable(name))
                discard(matches, player.asPlayer)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Mitchell Malloy"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eaa8f485-0f3d-4a0b-bcdf-6c27d1d2bce0.jpg?1783933132"
        ruling("2019-06-14", "You name the card as Cabal Therapist’s reflexive triggered ability resolves, not as it’s put onto the stack. Then the targeted player reveals their hand and discards if appropriate. No player may choose to take actions between you naming the card and the targeted player revealing and discarding.")
    }
}
