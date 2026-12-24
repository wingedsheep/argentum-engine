package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AstralDrift = card("Astral Drift") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever you cycle this card or cycle another card while this enchantment is on the battlefield, " +
        "you may exile target creature. If you do, return that card to the battlefield under its owner's " +
        "control at the beginning of the next end step.\n" +
        "Cycling {2}{W} ({2}{W}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}{W}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.Exile(t) then Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.EXILE)
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.cycles()
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.Exile(t) then Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.EXILE)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Anna Steinbauer"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5be49ed9-a078-4a57-a84a-03cfaf184fef.jpg?1783933166"
        ruling("2019-06-14", "If you cycle a card during a player's end step, the exiled creature will remain exiled until the next turn's end step.")
        ruling("2019-06-14", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2019-06-14", "Astral Drift's triggered ability resolves before the cycling ability does. You won't draw until after you choose the target and choose whether to exile the creature.")
        ruling("2019-06-14", "Auras attached to the exiled creature will be put into their owners' graveyards. Equipment attached to the exiled creature will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist. Once the exiled creature returns, it's considered a new object with no relation to the object that it was.")
    }
}
