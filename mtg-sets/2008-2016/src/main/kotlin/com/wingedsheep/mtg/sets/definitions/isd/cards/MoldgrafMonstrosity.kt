package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Moldgraf Monstrosity
 * {4}{G}{G}{G}
 * Creature — Insect
 * 8/8
 * Trample
 * When this creature dies, exile it, then return two creature cards at random from your
 * graveyard to the battlefield.
 *
 * The exile runs first and is keyed on `fromZone = GRAVEYARD`, so Moldgraf can't return itself;
 * if it already left the graveyard, the exile does nothing and the two cards still return.
 */
val MoldgrafMonstrosity = card("Moldgraf Monstrosity") {
    manaCost = "{4}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    oracleText = "Trample\nWhen this creature dies, exile it, then return two creature cards at random " +
        "from your graveyard to the battlefield."
    power = 8
    toughness = 8
    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            run(Effects.Move(EffectTarget.Self, Zone.EXILE, fromZone = Zone.GRAVEYARD))
            val creatures = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature))
            val chosen = chooseRandom(2, from = creatures)
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "194"
        artist = "Tomasz Jedruszek"
        flavorText = "The border between life and death is as thin as a layer of topsoil."
        imageUri =
            "https://cards.scryfall.io/normal/front/f/3/f387c86a-702f-4f86-bcb9-d2bfa46fd211.jpg?1783940913"
        ruling("2011-09-22", "If Moldgraf Monstrosity's ability can't exile it (perhaps because it's not still in the graveyard when the ability resolves), the two creature cards are still returned to the battlefield.")
        ruling("2011-09-22", "If two Moldgraf Monstrosities die simultaneously, the first ability to resolve could return the other Moldgraf Monstrosity to the battlefield. If it does, the second Moldgraf Monstrosity's ability won't exile it but it will return two more creature cards to the battlefield.")
    }
}
