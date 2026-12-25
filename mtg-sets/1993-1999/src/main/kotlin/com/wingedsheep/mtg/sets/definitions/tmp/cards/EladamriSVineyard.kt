package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val EladamriSVineyard = card("Eladamri's Vineyard") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's first main phase, that player adds {G}{G}."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.ForEachPlayer(Player.TriggeringPlayer, Effects.AddMana(Color.GREEN, 2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "223"
        artist = "Ron Chironna"
        flavorText = "The mushroom wine made Gerrard's head spin, and his stomach soon followed suit."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8531643-5657-44b6-89d1-9cdf67ed09c4.jpg?1783946619"
        ruling("2007-05-01", "This ability is not optional.")
        ruling("2004-10-04", "It will not trigger a second time in a turn, even if you cast a spell that gives you a third main phase.")
        ruling("2004-10-04", "Only the first main phase each turn is considered a precombat main phase, even if other combat phases are created (with Relentless Assault, for example).")
    }
}
