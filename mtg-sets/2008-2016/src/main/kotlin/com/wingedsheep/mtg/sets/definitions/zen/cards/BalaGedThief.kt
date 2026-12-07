package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Bala Ged Thief
 * {3}{B}
 * Creature — Human Rogue Ally
 * 2/2
 * Whenever this creature or another Ally you control enters, target player reveals a number of
 * cards from their hand equal to the number of Allies you control. You choose one of them. That
 * player discards that card.
 *
 * Rally trigger over Allies you control (this creature's own arrival included). The reveal count
 * is read on resolution and counts Ally permanents, not just creatures. The targeted player picks
 * which cards to reveal (all of them when their hand is no larger than the count); you then pick
 * the discard from among the revealed cards — the Thieving Sprite shape with an Ally count.
 */
val BalaGedThief = card("Bala Ged Thief") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue Ally"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature or another Ally you control enters, target player reveals a number of cards from their hand equal to the number of Allies you control. You choose one of them. That player discards that card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.TargetPlayer))
            val revealed = chooseExactly(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Ally")).count(),
                from = hand,
                chooser = Chooser.TargetPlayer,
                prompt = "Choose cards to reveal",
                selectedLabel = "Reveal",
            )
            reveal(revealed)
            val chosen = chooseExactly(
                1,
                from = revealed,
                chooser = Chooser.Controller,
                prompt = "Choose a revealed card for that player to discard",
                selectedLabel = "Discard",
            )
            move(
                chosen,
                CardDestination.ToZone(Zone.GRAVEYARD, Player.TargetPlayer),
                moveType = MoveType.Discard,
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b4598ec-cf36-4a51-9f67-b91c146c3c4f.jpg?1783942157"
    }
}
