package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StampedeSurfer = card("Stampede Surfer") {
    manaCost = "{3}{R/G}{R/G}"
    colorIdentity = "GR"
    typeLine = "Creature — Human Warrior"
    power = 4
    toughness = 4
    oracleText = "Haste\n" +
        "Whenever this creature attacks, for each opponent, you create a 2/2 green Boar creature token that's tapped and attacking that opponent."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.CreateToken(
                power = 2, toughness = 2, colors = setOf(Color.GREEN), creatureTypes = setOf("Boar"),
                controller = EffectTarget.PlayerRef(Player.ControllerOfSource),
                tapped = true, attacking = true, attackedPlayer = EffectTarget.Controller
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Brian Valeza"
        flavorText = "\"This little piggy goes to war!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e782e90-d6e5-4a55-87a8-3bd6dce1b67a.jpg?1783912570"
        ruling("2024-02-02", "The token creatures all enter the battlefield at the same time.")
        ruling("2024-02-02", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won't trigger. If there are any costs to have a creature attack, those costs won't apply to the tokens.")
    }
}
