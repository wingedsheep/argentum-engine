package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val NautiloidShip = card("Nautiloid Ship") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "When this Vehicle enters, exile target player's graveyard.\n" +
        "Whenever this Vehicle deals combat damage to a player, you may put a creature card exiled with " +
        "this Vehicle onto the battlefield under your control.\n" +
        "Crew 3"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            exile(gather(Zone.GRAVEYARD, Player.TargetPlayer), owner = Player.TargetPlayer, linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromLinkedExile())
            move(chooseUpTo(1, cards, filter = GameObjectFilter.Creature), CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    keywordAbility(KeywordAbility.crew(3))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "328"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4e2f75e-75f3-4255-969f-0eab32f7bd1e.jpg?1783922669"
        ruling("2022-06-10", "If Nautiloid Ship leaves the battlefield and later returns to the battlefield, it is a new object with no memory of its previous existence. Specifically, you can't use its third ability to put cards onto the battlefield that were exiled with it the last time it was on the battlefield.")
    }
}
