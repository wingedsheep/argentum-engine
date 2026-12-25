package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RadioactiveMan = card("Radioactive Man") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Scientist Villain"
    power = 3
    toughness = 5
    oracleText = "Deathtouch\n" +
        "Whenever Radioactive Man deals combat damage to a player, that player loses half their life, " +
        "rounded up."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.LoseHalfLife(roundUp = true, target = EffectTarget.PlayerRef(Player.TriggeringPlayer), lifePlayer = Player.TriggeringPlayer)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "665"
        artist = "Lars Grant-West"
        flavorText = "\"Radiation is my plaything—but now it will become your doom!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a195220-26ce-4254-9dd9-7ecf89569b51.jpg?1783903058"
    }
}
