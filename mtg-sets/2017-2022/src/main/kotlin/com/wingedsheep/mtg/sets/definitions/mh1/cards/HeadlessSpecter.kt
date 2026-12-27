package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeadlessSpecter = card("Headless Specter") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Specter"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Hellbent — Whenever this creature deals combat damage to a player, if you have no cards in hand, that player discards a card at random."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        interveningIf = Conditions.CardsInHandAtMost(0)
        effect = Patterns.Hand.discardRandom(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "Anastasia Ovchinnikova"
        flavorText = "No tongue to chant, yet the forsaken hymn still emanates from its body."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/888b4b76-6af9-4479-8cfd-cde3b8694fe5.jpg?1783933125"
    }
}
