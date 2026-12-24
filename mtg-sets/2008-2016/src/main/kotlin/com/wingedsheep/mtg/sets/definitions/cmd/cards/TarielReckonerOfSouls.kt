package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val TarielReckonerOfSouls = card("Tariel, Reckoner of Souls") {
    manaCost = "{4}{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Angel"
    power = 4
    toughness = 7
    oracleText = "Flying, vigilance\n" +
        "{T}: Choose a creature card at random from target opponent's graveyard. Put that card onto the " +
        "battlefield under your control."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)
    activatedAbility {
        cost = Costs.Tap
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, Player.TargetOpponent, GameObjectFilter.Creature)
            val chosen = chooseRandom(1, creatures)
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "229"
        artist = "Wayne Reynolds"
        flavorText = "\"After death you face paradise, damnation, or Tariel.\"\n—Priest's teaching"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c09448cf-70c9-494d-90e2-63a958b49bcd.jpg?1783941167"
        ruling("2011-09-22", "The creature card is chosen at random from among creature cards in the target opponent's graveyard as the ability resolves. Players can respond to the ability knowing the targeted player, but they won't know which creature card is about to enter.")
        ruling("2011-09-22", "The only target of this ability is the opponent.")
    }
}
