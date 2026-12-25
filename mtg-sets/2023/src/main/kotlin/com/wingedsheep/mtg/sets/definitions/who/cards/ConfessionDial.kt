package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ConfessionDial = card("Confession Dial") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters, surveil 3.\n" +
        "{T}: Target legendary creature card in your graveyard gains escape until end of turn. The escape " +
        "cost is equal to its mana cost plus exile three other cards from your graveyard. (You may cast it " +
        "from your graveyard for its escape cost this turn.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Surveil(3)
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter(GameObjectFilter.Creature.legendary().ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.GrantEscape(t, additionalCost = Costs.additional.ExileOtherCards(3))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "173"
        artist = "Narendra Bintara Adi"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df2e0de7-e29d-432e-8782-766c0c31c05d.jpg?1783914617"
        ruling("2023-10-13", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
        ruling("2023-10-13", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2023-10-13", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. You may pay any optional additional costs the spell has, such as kicker costs. If it has any mandatory additional costs, you must pay those.")
        ruling("2023-10-13", "If a spell you're casting with escape has an additional cost of discarding cards or sacrificing permanents, you may exile cards discarded or sacrificed this way to pay that part of its escape cost.")
        ruling("2023-10-13", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2023-10-13", "Escape's permission doesn't change when you may cast the spell from your graveyard.")
        ruling("2023-10-13", "After an escaped permanent spell resolves, it enters the battlefield and will return to its owner's graveyard if it dies later.")
        ruling("2024-01-12", "When you surveil, you may put all the cards you look at back on top of your library, you may put all of those cards into your graveyard, or you may put some of those cards on top and the rest of them into your graveyard.")
    }
}
