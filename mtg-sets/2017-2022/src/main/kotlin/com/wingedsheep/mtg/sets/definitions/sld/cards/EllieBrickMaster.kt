package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EllieBrickMaster = card("Ellie, Brick Master") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Survivor"
    power = 2
    toughness = 1
    oracleText = "Distract the Horde — Whenever a player attacks one of your opponents, that attacking player creates a tapped 1/1 black Fungus Zombie creature token named Cordyceps Infected that's attacking that opponent.\n" +
        "Partner—Survivors (You can have two commanders if both have this ability.)"

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacksAPlayer(attacked = Player.EachOpponent)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            name = "Cordyceps Infected",
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Fungus", "Zombie"),
            tapped = true,
            attacking = true,
            controller = EffectTarget.PlayerRef(Player.ActivePlayer),
            attackedPlayer = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    keywordAbility(KeywordAbility.partnerNamed("Survivors"))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2197"
        artist = "Irvin Rodriguez"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e973462f-589d-4c53-81d7-075ec1d5a9b4.jpg?1783905138"
    }
}
