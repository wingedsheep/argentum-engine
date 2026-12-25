package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LobeliaDefenderOfBagEnd = card("Lobelia, Defender of Bag End") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Halfling Citizen"
    power = 2
    toughness = 2
    oracleText = "When Lobelia enters, look at the top card of each opponent's library and exile those cards face " +
        "down.\n" +
        "{T}, Sacrifice an artifact: Choose one —\n" +
        "• Until end of turn, you may play a card exiled with Lobelia without paying its mana cost.\n" +
        "• Each opponent loses 2 life and you gain 2 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(1, Player.EachOpponent))
            move(cards, CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN,
                linkToSource = true, lookableInExile = true)
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = ModalEffect.chooseOne(
            mode("Play a card exiled with Lobelia for free this turn") {
                effect = Effects.Pipeline {
                    val cards = gather(CardSource.FromLinkedExile())
                    run(Effects.GrantMayPlayFromExile(cards, maxPlays = 1))
                    run(Effects.GrantPlayWithoutPayingCost(cards))
                }
            },
            mode("Each opponent loses 2 life and you gain 2 life") {
                effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(2)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Caroline Gariba"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d67a523-bda9-4f8b-bd50-dc015f9b4b7a.jpg?1783916031"
        ruling("2023-06-16", "You may look at these face-down exiled cards any time you wish. No other player may look at the face-down cards you exiled with Lobelia, Defender of Bag End, even if another player takes control of it.")
        ruling("2023-06-16", "If Lobelia, Defender of Bag End leaves the battlefield, and later another Lobelia, Defender of Bag End enters the battlefield, it is a new object (even if the two were represented by the same card). You can't play cards exiled by the original Lobelia, Defender of Bag End with the second ability of the new Lobelia, Defender of Bag End.")
        ruling("2023-06-16", "If the spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-06-16", "To play a card using the permission granted by the first mode of Lobelia, Defender of Bag End's activated ability, you must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can play a land from exile this way only during your main phase while the stack is empty, and only if you have an available land play remaining for the turn.")
        ruling("2023-06-16", "If you cast a spell \"without paying its mana cost\", you can't choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
    }
}
