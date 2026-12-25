package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedLoyaltyAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LilianasTalent = card("Liliana's Talent") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant planeswalker\n" +
        "Enchanted planeswalker has \"[−8]: Put all creature cards from all graveyards onto the battlefield " +
        "under your control.\"\n" +
        "Whenever a creature deals damage to enchanted planeswalker, destroy that creature."

    auraTarget = TargetObject(filter = TargetFilter.Planeswalker)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedLoyaltyAbility(-8) {
                effect = Effects.Pipeline {
                    val creatures = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Creature)
                    move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                }
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dealsDamage(Recipient.Object(GameObjectFilter.Planeswalker.attachedToBySource()))
        effect = Effects.Destroy(EffectTarget.DamageSource)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "A. M. Sartor"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb49be5e-142b-4077-87e3-a17584205f37.jpg?1783917246"
        ruling("2023-04-14", "The last ability of Liliana's Talent will trigger whenever a creature deals any damage to the enchanted planeswalker, not just combat damage.")
        ruling("2023-04-14", "You can activate one loyalty ability of each planeswalker you control during each of your turns, whether that ability is one it always has or the one it gains because of Liliana's Talent.")
    }
}
