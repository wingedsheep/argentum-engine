package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IntellectDevourer = card("Intellect Devourer") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 2
    toughness = 4
    oracleText = "Devour Intellect — When this creature enters, each opponent exiles a card from their hand until " +
        "this creature leaves the battlefield.\n" +
        "Body Thief — You may play lands and cast spells from among cards exiled with this creature. If " +
        "you cast a spell this way, you may spend mana as though it were mana of any color to cast it."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.If(Conditions.SourceInZone(Zone.BATTLEFIELD), Effects.Pipeline {
            val taken = collectFrom(Player.EachOpponent) {
                chooseExactly(1, gather(Zone.HAND))
            }
            run(Effects.ForEachInCollection(taken, Effects.MoveUntilSourceLeaves(EffectTarget.IterationEntity, Zone.EXILE)))
        })
    }

    staticAbility {
        ability = GrantMayCastFromLinkedExile(filter = GameObjectFilter.Any, withAnyManaColor = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a52d30a3-a436-4854-91e9-2c359c40457b.jpg?1783922758"
        ruling("2022-06-10", "You must still follow all normal timing rules for cards played this way. For example, you may play a land exiled this way only during your main phase and only if you haven't played a land yet this turn.")
        ruling("2022-06-10", "If Intellect Devourer leaves the battlefield before the Devour Intellect ability resolves, opponents won't exile any cards from their hands.")
        ruling("2022-06-10", "If a card exiled with the Devour Intellect leaves exile for any reason (most likely because it was played using the Body Thief ability), it won't be returned to the opponent's hand if Intellect Devourer leaves the battlefield.")
    }
}
