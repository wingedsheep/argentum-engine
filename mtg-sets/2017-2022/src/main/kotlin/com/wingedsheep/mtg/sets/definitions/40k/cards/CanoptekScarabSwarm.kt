package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val CanoptekScarabSwarm = card("Canoptek Scarab Swarm") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Feeder Mandibles — When this creature enters, exile target player's graveyard. For each artifact " +
        "or land card exiled this way, create a 1/1 colorless Insect artifact creature token with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, t.asPlayer, GameObjectFilter.Any))
            exile(cards, t.asPlayer)
            val matching = filter(cards, GameObjectFilter.Artifact or GameObjectFilter.Land)
            run(Effects.CreateToken(
                    power = 1, toughness = 1, count = matching.count,
                    creatureTypes = setOf("Insect"),
                    keywords = setOf(Keyword.FLYING),
                    artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/9/a/9af00a97-9938-4ab2-938a-669cdfe4332a.jpg?1783920658"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Alexey Kruglov"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3ce2021c-1422-4901-a554-2d4fab72c8e4.jpg?1783920826"
        ruling("2022-10-07", "If an exiled card is both an artifact card and a land card, you will create one token, not two.")
    }
}
