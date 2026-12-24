package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.MarkMustAttackEffect
import com.wingedsheep.sdk.scripting.effects.MustAttackWindow
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SilverSurferGalactussHerald = card("Silver Surfer, Galactus's Herald") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Legendary Creature — Alien Hero"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "When Silver Surfer enters, you may search your library for a card named Galactus, Devourer of " +
        "Worlds, reveal it, put it into your hand, then shuffle.\n" +
        "Whenever Silver Surfer deals combat damage to a player, until the end of your next turn, target " +
        "creature attacks that player each combat if able."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Galactus, Devourer of Worlds"), reveal = true
        ))
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.Creature)
        effect = MarkMustAttackEffect(
            target = t, window = MustAttackWindow.ThroughYourNextTurn,
            defender = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Irvin Rodriguez"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b463462f-8044-4e57-b96e-408a9f4e0974.jpg?1783903299"
    }
}
