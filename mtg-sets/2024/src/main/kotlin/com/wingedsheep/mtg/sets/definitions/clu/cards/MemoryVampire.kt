package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val MemoryVampire = card("Memory Vampire") {
    manaCost = "{4}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Creature — Vampire Detective"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, any number of target players each mill that many cards. Then you may collect evidence 9. When you do, you may cast target nonland card from defending player's graveyard without paying its mana cost."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        target(TargetPlayer(unlimited = true))
        effect = Effects.ForEachTarget(
            Patterns.Library.mill(DynamicAmounts.triggerDamageAmount(), EffectTarget.PlayerRef(Player.ContextPlayer(0)))
        ) then Effects.ReflexiveTrigger(action = Effects.CollectEvidence(9)) {
            val card = target(TargetFilter(
                GameObjectFilter.Nonland.ownedBy(EffectTarget.PlayerRef(Player.DefendingPlayer)),
                zone = Zone.GRAVEYARD
            ))
            effect = Effects.Pipeline {
                val chosen = gather(CardSource.Entity(card))
                run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(chosen)))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d0704a4-8961-43f5-86ed-3f7b43abcf26.jpg?1783912573"
        ruling("2024-02-02", "Once you've announced that you're casting a spell, players can't take actions until you've finished doing so. Notably, opponents can't try to remove cards from your graveyard to stop you from collecting evidence.")
        ruling("2024-02-02", "You don't choose a target nonland card at the time Memory Vampire's last ability triggers. Rather, a second \"reflexive\" ability triggers when you collect evidence 9 this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
        ruling("2024-02-02", "You don't have to choose any target players for Memory Vampire's last ability if you don't want to. In that case, the ability will still resolve and you'll have the opportunity to collect evidence 9.")
        ruling("2024-02-02", "If you can't exile enough cards to meet or exceed the required mana value, you can't choose to collect evidence at all.")
    }
}
