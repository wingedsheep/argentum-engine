package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KashiTribeElite = card("Kashi-Tribe Elite") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake Warrior"
    power = 2
    toughness = 3
    oracleText = "Legendary Snakes you control have shroud. (They can't be the targets of spells or abilities.)\n" +
        "Whenever this creature deals combat damage to a creature, tap that creature and it doesn't untap during its controller's next untap step."

    staticAbility {
        ability = GrantKeyword(
            Keyword.SHROUD,
            GroupFilter(GameObjectFilter.Permanent.legendary().withSubtype("Snake").youControl())
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        effect = Effects.Tap(EffectTarget.TriggeringEntity) then
            Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                EffectTarget.TriggeringEntity,
                Duration.UntilAfterAffectedControllersNextUntap(),
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d12adf2d-ebf9-464e-9957-c8518d364a40.jpg?1783944137"
    }
}
