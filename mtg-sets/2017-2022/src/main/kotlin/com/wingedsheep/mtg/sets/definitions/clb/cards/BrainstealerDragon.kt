package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BrainstealerDragon = card("Brainstealer Dragon") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dragon Horror"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "At the beginning of your end step, exile the top card of each opponent's library. You may play " +
        "those cards for as long as they remain exiled. If you cast a spell this way, you may spend mana " +
        "as though it were mana of any color to cast it.\n" +
        "Whenever a nonland permanent an opponent owns enters the battlefield under your control, they " +
        "lose life equal to its mana value."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val exiled = collectFrom(Player.EachOpponent) {
                moveTracked(gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.You)), CardDestination.ToZone(Zone.EXILE))
            }
            run(Effects.GrantMayPlayFromExile(exiled, MayPlayExpiry.Permanent, withAnyManaColor = true))
        }
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.NonlandPermanent.youControl().ownedByOpponent()).enters()
        effect = Effects.LoseLife(DynamicAmounts.triggeringManaValue(), EffectTarget.PlayerRef(Player.OwnerOfTriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "621"
        artist = "Brent Hollowell"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdeda32b-9c70-47c6-bfbe-06b651af1ce1.jpg?1783922533"
    }
}
