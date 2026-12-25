package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HedronDetonator = card("Hedron Detonator") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Artificer"
    power = 2
    toughness = 3
    oracleText = "Whenever an artifact you control enters, this creature deals 1 damage to target opponent.\n" +
        "{T}, Sacrifice two artifacts: Exile the top card of your library. You may play that card this turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.youControl()).enters()
        val t = target(Targets.Opponent)
        effect = Effects.DealDamage(1, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeMultiple(2, GameObjectFilter.Artifact))
        effect = Patterns.Exile.impulse()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Caroline Gariba"
        flavorText = "\"*Compleat* this!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f1ccee1-20d1-48f2-ae90-a7a78172e05d.jpg?1783917283"
        ruling("2023-04-14", "If you don’t play the card, it will remain exiled.")
        ruling("2023-04-14", "Playing the card exiled with Hedron Detonator follows the normal rules for playing that card. You must pay its costs, and you must follow all applicable timing rules. For example, if the card is a creature card, you can cast that card by paying its mana cost only during your main phase while the stack is empty.")
        ruling("2023-04-14", "Unless an effect allows you to play additional lands that turn, you can play a land card exiled with Hedron Detonator only if you haven’t played a land yet that turn.")
        ruling("2023-04-14", "You may play the card exiled with Hedron Detonator even if Hedron Detonator leaves the battlefield or you lose control of it.")
    }
}
