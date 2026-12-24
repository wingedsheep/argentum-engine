package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LiesaShroudOfDusk = card("Liesa, Shroud of Dusk") {
    manaCost = "{2}{W}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Angel"
    power = 5
    toughness = 5
    oracleText = "Rather than pay {2} for each previous time you've cast this spell from the command zone this " +
        "game, pay 2 life that many times.\n" +
        "Flying, lifelink\n" +
        "Whenever a player casts a spell, they lose 2 life."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    commanderTaxLife = 2

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "286"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e32453a1-1fd9-4bda-aaa8-7c287e4c2587.jpg?1783928770"
        ruling("2020-11-10", "Liesa's first ability isn't optional. You can't choose to pay mana to cover the \"commander tax,\" even if you have that mana available.")
        ruling("2020-11-10", "Liesa's first ability applies only to the \"commander tax.\" If there are any other additional costs to cast Liesa, those costs must be paid as normal.")
        ruling("2020-11-10", "Liesa's last ability will resolve before the spell that caused it to trigger.")
    }
}
