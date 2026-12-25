package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DuelistsFlame = card("Duelist's Flame") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Until end of turn, target blocked creature you control gets +X/+0 and gains trample and \"Whenever " +
        "this creature deals combat damage to a player, look at that many cards from the top of your " +
        "library. Exile up to one nonland card from among them and put the rest on the bottom of your " +
        "library in a random order. You may cast the exiled card without paying its mana cost.\""

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.youControl().blocked()))
        effect = Effects.ModifyStats(DynamicAmounts.castX(), DynamicAmounts.fixed(0), t) then
            Effects.GrantKeyword(Keyword.TRAMPLE, t) then
            Effects.GrantTriggeredAbility(
                grantedTriggeredAbility {
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                    effect = Effects.Pipeline {
                        val top = gather(CardSource.TopOfLibrary(DynamicAmounts.triggerDamageAmount()))
                        val chosen = chooseUpTo(1, top, filter = GameObjectFilter.Nonland, prompt = "Exile up to one nonland card")
                        exile(chosen)
                        toLibraryBottom(exclude(top, chosen), order = CardOrder.Random)
                        castOneForFree(chosen)
                    }
                }, t
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "452"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/230e997e-3736-4afd-8571-1cc1b1d6ed96.jpg?1783904653"
        ruling("2025-10-02", "If the exiled card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2025-10-02", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the spell.")
        ruling("2025-10-02", "You cast the exiled card while the triggered ability ability is resolving and still on the stack. You can't wait to cast it later in the turn. Timing restrictions based on the card's type are ignored.")
    }
}
