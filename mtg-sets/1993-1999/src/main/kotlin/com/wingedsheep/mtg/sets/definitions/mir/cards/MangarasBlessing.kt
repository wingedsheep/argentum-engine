package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ZoneChangeCause
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MangarasBlessing = card("Mangara's Blessing") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "You gain 5 life.\n" +
        "When a spell or ability an opponent controls causes you to discard this card, you gain 2 life, " +
        "and you return this card from your graveyard to your hand at the beginning of the next end step."

    spell {
        effect = Effects.GainLife(5)
    }

    triggeredAbility {
        trigger = Triggers.self.isDiscarded(cause = ZoneChangeCause.DiscardedByOpponentEffect)
        effect = Effects.GainLife(2) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "David A. Cherry"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0125f79-ff68-4fb9-b309-8d277259f323.jpg?1783947120"
        ruling("2004-10-04", "The 2 life from having it discarded is gained when the triggered ability resolves, not at end of turn. Only the return to hand is done at end of turn.")
        ruling("2004-10-04", "The Mangara's Blessing card is only returned if it is still in the graveyard at end of turn and never left the graveyard in the meantime.")
    }
}
