package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFalconAirshipRestored = card("The Falcon, Airship Restored") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact — Vehicle"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever The Falcon deals combat damage to a player, you may sacrifice it. When you do, return " +
        "target creature card from your graveyard to the battlefield.\n" +
        "{4}{B}: Return this card from your graveyard to the battlefield tapped.\n" +
        "Crew 2"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            optional = true,
        ) {
            val t = target(TargetFilter.CreatureInYourGraveyard)
            effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        }
    }

    activatedAbility {
        cost = Costs.Mana("{4}{B}")
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, ZonePlacement.Tapped, fromZone = Zone.GRAVEYARD)
        activateFromZone = Zone.GRAVEYARD
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Kotakan"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/080fc2be-d463-4e8e-ba42-8f3cb0c95ed3.jpg?1783906359"
        ruling("2025-06-06", "You don't choose a target for The Falcon's second ability at the time it triggers. Rather, a second \"reflexive\" ability triggers when you sacrifice The Falcon this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
    }
}
