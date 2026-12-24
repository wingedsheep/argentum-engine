package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val NazahnReveredBladesmith = card("Nazahn, Revered Bladesmith") {
    manaCost = "{4}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Cat Artificer"
    power = 5
    toughness = 4
    oracleText = "When Nazahn enters, search your library for an Equipment card and reveal it. If you reveal a card " +
        "named Hammer of Nazahn this way, put it onto the battlefield. Otherwise, put that card into your " +
        "hand. Then shuffle.\n" +
        "Whenever an equipped creature you control attacks, you may tap target creature defending player " +
        "controls."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val equipment = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Any.withSubtype(Subtype.EQUIPMENT)),
                search = true,
            )
            val card = chooseUpTo(1, equipment, prompt = "Search your library for an Equipment card")
            reveal(card)
            val (hammer, other) = filterSplit(card, GameObjectFilter.Any.named("Hammer of Nazahn"))
            move(hammer, CardDestination.ToZone(Zone.BATTLEFIELD))
            toHand(other)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().equipped()).attacks()
        val t = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.May(Effects.Tap(t))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "44"
        artist = "Victor Adame Minguez"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f21a5b4-1cfa-466b-8a16-a8b11f20b818.jpg?1783935935"
        ruling("2017-08-25", "If more than one equipped creature you control attacks, Nazahn's last ability triggers once for each of those creatures. It doesn't trigger additional times for additional Equipment attached to an attacking creature.")
        ruling("2017-08-25", "If a creature is attacking a planeswalker, its controller is that creature's defending player.")
        ruling("2017-08-25", "Nazahn's last ability can target a creature controlled only by the defending player who is being attacked by the attacking creature that caused the ability to trigger. For example, if an unequipped Nazahn is attacking player A and an equipped creature is attacking player B, Nazahn's ability can target only a creature player B controls.")
    }
}
