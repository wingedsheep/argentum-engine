package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val ExplosionOfRiches = card("Explosion of Riches") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Draw a card, then each other player may draw a card. Whenever a card is drawn this way, Explosion " +
        "of Riches deals 5 damage to target opponent chosen at random from among your opponents."

    spell {
        val draw = Effects.ReflexiveTrigger(
            action = Effects.DrawCards(1),
            optional = false,
        ) {
            val chosen = target(TargetOpponent(chooser = TargetChooser.Random))
            effect = Effects.DealDamage(5, chosen)
        }
        effect = Effects.Pipeline {
            run(draw)
            val drawing = collectFrom(Player.EachOtherPlayer) {
                runStoringCollection { key -> Effects.May(Effects.StorePlayerIn(key), prompt = "Draw a card?") }
            }
            run(Effects.ForEachPlayer(drawing.asPlayers, draw))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "176"
        artist = "Chris Seaman"
        flavorText = "\"You've got how much gold there?\""
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da2f3dd5-a943-447b-8c76-8f69f06cefa4.jpg?1783928818"
        ruling("2020-11-10", "Explosion of Riches goes on the stack without a target. While the spell is resolving, you draw a card, then each other player in turn order chooses whether to draw a card. After that, each other player who chose to draw a card does so. Finally, Explosion of Riches's reflexive triggered ability triggers for each card drawn while it was resolving, and those abilities are put on the stack with random targets chosen.")
    }
}
