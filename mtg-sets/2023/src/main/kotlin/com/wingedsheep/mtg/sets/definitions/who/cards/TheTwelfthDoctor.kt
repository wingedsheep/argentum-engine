package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheTwelfthDoctor = card("The Twelfth Doctor") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 4
    toughness = 4
    oracleText = "The first spell you cast from anywhere other than your hand each turn has demonstrate. (When you " +
        "cast that spell, you may copy it. If you do, choose an opponent to also copy it. A copy of a " +
        "permanent spell becomes a token.)\n" +
        "Whenever you copy a spell, put a +1/+1 counter on The Twelfth Doctor."

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.spellsCastThisTurn() - DynamicAmounts.spellsCastThisTurn(fromZone = Zone.HAND), ComparisonOperator.EQ, 1)
        effect = Effects.May(
            Effects.CopyTargetSpell(EffectTarget.TriggeringEntity) then
                Effects.ChooseOpponent() then
                Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copier = Player.ChosenOpponent)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.copies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/2400d681-05ef-43b1-b720-c15ca4226c27.jpg?1783914621"
        ruling("2023-10-13", "This means that if you cast a spell with demonstrate and both you and an opponent copy it, the opponent's copy will resolve first, then your copy will resolve, and finally the original spell will resolve.")
        ruling("2023-10-13", "If the spell requires targets, you choose the target of the original spell as you cast it. If you create a copy of the spell, you may choose new targets for the copy as you create that copy. Similarly, the opponent you chose to create a copy may choose new targets for that copy as it's created. In other words, your opponent will know the targets of your original spell and your copy when choosing the new targets, if any, for their copy.")
        ruling("2023-10-13", "You choose whether to make a copy as the demonstrate ability resolves. This happens before the original spell resolves. Your copy goes on the stack above the original spell.")
        ruling("2023-10-13", "If you cast the spell and choose not to copy it, no opponent will get to copy it either.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If any additional or alternative costs were paid to cast the spell with demonstrate, the copies will see those choices as well. For example, if the spell has a kicker ability and was kicked, the copies will also be kicked.")
        ruling("2023-10-13", "If the spell had an X value chosen for it as it was cast, the copies will have the same value of X.")
        ruling("2023-10-13", "If you copy a spell with demonstrate, you then immediately choose an opponent. If they copy the spell, it goes on top of the stack.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If the spell with demonstrate had any modes chosen for it as it was cast, the copies will have the same modes chosen for it.")
    }
}
