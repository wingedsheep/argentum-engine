package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player

val FireLordOzai = card("Fire Lord Ozai") {
    manaCost = "{3}{B}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Human Noble"
    power = 4
    toughness = 4
    oracleText = "Whenever Fire Lord Ozai attacks, you may sacrifice another creature. If you do, add an amount of " +
        "{R} equal to the sacrificed creature's power. Until end of combat, you don't lose this mana as " +
        "steps end.\n" +
        "{6}: Exile the top card of each opponent's library. Until end of turn, you may play one of those " +
        "cards without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.May(Effects.IfYouDo(
            Effects.SacrificeOwn(GameObjectFilter.Creature, excludeSource = true),
            Effects.AddMana(Color.RED, DynamicAmounts.totalPowerSacrificedThisWay(), expiry = ManaExpiry.END_OF_COMBAT),
            successCriterion = SuccessCriterion.PermanentsSacrificed
        ))
    }

    activatedAbility {
        cost = Costs.Mana("{6}")
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(1, Player.EachOpponent))
            val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
            run(Effects.GrantMayPlayFromExile(exiled, maxPlays = 1))
            run(Effects.GrantPlayWithoutPayingCost(exiled))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "104"
        artist = "Ryuichi Sakuma"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77e548c9-8bed-40c3-bcdd-9d97a82c885d.jpg?1783904825"
        ruling("2025-10-02", "You must follow normal time restrictions for cards cast using Fire Lord Ozai's activated ability. For example, if you exile a creature card, it can only be cast in your main phase when the stack is empty. Notably, you usually cannot cast a creature card exiled with this ability on your opponent's turn unless it has flash.")
    }
}
