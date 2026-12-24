package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val TemptWithImmortality = card("Tempt with Immortality") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Tempting offer — Return a creature card from your graveyard to the battlefield. Each opponent may " +
        "return a creature card from their graveyard to the battlefield. For each opponent who does, " +
        "return a creature card from your graveyard to the battlefield."

    spell {
        effect = Effects.Pipeline {
            val first = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            move(
                chooseExactly(1, first, prompt = "Return a creature card from your graveyard"),
                CardDestination.ToZone(Zone.BATTLEFIELD),
            )
            // An opponent accepts by choosing a card to return. Gather all choices before
            // moving any cards, so creatures returned for the opponents enter together.
            val accepted = collectFrom(Player.EachOpponent) {
                val available = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
                chooseUpTo(1, available, prompt = "Accept the offer by returning a creature card, or choose none")
            }
            move(accepted, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
            run(
                Effects.Repeat(
                    accepted.count,
                    Effects.Pipeline {
                        val more = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
                        move(
                            chooseExactly(1, more, prompt = "Return another creature card from your graveyard"),
                            CardDestination.ToZone(Zone.BATTLEFIELD),
                        )
                    }
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Philip Straub"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c87ff489-2d9c-4f04-a169-9eafb046dd7e.jpg?1783939672"
        ruling("2013-10-17", "After each opponent has decided, the effect happens simultaneously for each one who accepted the offer. Then, the effect happens again for you a number of times equal to the number of opponents who accepted.")
        ruling("2013-10-17", "None of the creature cards in graveyards are targeted. The cards are chosen as Tempt with Immortality resolves.")
        ruling("2013-10-17", "Your opponents decide in turn order whether or not they accept the offer, starting with the opponent on your left. Each opponent will know the decisions of previous opponents in turn order when making their decision.")
    }
}
