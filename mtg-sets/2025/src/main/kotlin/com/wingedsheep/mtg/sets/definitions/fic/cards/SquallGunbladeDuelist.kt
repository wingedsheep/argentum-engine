package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val SquallGunbladeDuelist = card("Squall, Gunblade Duelist") {
    manaCost = "{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Human Mercenary"
    power = 3
    toughness = 2
    oracleText = "First strike\n" +
        "As Squall enters, choose a number.\n" +
        "Whenever one or more creatures attack one of your opponents, if any of those creatures have power " +
        "or toughness equal to the chosen number, Squall deals damage equal to its power to defending player."

    keywords(Keyword.FIRST_STRIKE)

    replacementEffect(
        EntersWithChoice(choiceType = ChoiceType.NUMBER, minValue = 0, maxValue = Int.MAX_VALUE)
    )

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacksAPlayer(attacked = Player.EachOpponent)
        val chosen = DynamicAmounts.castChoice(ChoiceSlot.CHOSEN_NUMBER)
        val matching = GameObjectFilter.Creature.compareNumericProperty(CardNumericProperty.POWER, ComparisonOperator.EQ, chosen) or
            GameObjectFilter.Creature.compareNumericProperty(CardNumericProperty.TOUGHNESS, ComparisonOperator.EQ, chosen)
        interveningIf = Conditions.CollectionContainsMatch(CollectionSlot.TriggerCaptured, matching)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "453"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/682b9f3c-960b-4600-b650-eefd588071d3.jpg?1783904653"
        ruling("2025-10-02", "If Squall isn't on the battlefield as its last ability resolves, use its power as it last existed on the battlefield to determine how much damage the ability deals.")
        ruling("2025-10-02", "Squall's last ability checks the power and toughness of the attacking creatures at the moment it would trigger. If none of them have power or toughness equal to the chosen number, the ability won't trigger at all. If it does trigger, the ability will check the power and toughness of those creatures as it tries to resolve. If none of them have power or toughness equal to the chosen number, the ability won't resolve and none of its effects will happen. If any of those creatures have left the battlefield since the first time the ability checked their power and toughness, use their power and toughness as they last existed on the battlefield.")
    }
}
