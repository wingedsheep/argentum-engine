package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CloakOfConfusion = card("Cloak of Confusion") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "Whenever enchanted creature attacks and isn't blocked, you may have it assign no combat damage " +
        "this turn. If you do, defending player discards a card at random."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    triggeredAbility {
        trigger = Triggers.attached.attacksAndIsntBlocked()
        effect = Effects.May(
            Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.TriggeringEntity) then
                Patterns.Hand.discardRandom(1, EffectTarget.PlayerRef(Player.DefendingPlayer)),
            descriptionOverride = "have that creature assign no combat damage this turn so defending player discards a card at random"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Margaret Organ-Kean"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc45d103-0fca-4431-a5c0-869f0f9be93e.jpg?1783947505"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
