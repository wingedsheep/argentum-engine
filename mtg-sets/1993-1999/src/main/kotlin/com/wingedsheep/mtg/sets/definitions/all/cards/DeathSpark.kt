package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathSpark = card("Death Spark") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Death Spark deals 1 damage to any target.\n" +
        "At the beginning of your upkeep, if this card is in your graveyard with a creature card directly " +
        "above it, you may pay {1}. If you do, return this card to your hand."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInGraveyardWithAbove(GameObjectFilter.Creature)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}"),
            then = Effects.Move(EffectTarget.Self, Zone.HAND)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba841b44-475c-402c-ac11-763de0cf27d9.jpg?1783947179"
        ruling("2008-10-01", "A card is \"directly above\" another card in your graveyard if it was put into that graveyard later and there are no cards in between the two.")
        ruling("2008-10-01", "Players may not rearrange the cards in their graveyards.")
        ruling("2008-10-01", "If an effect or rule puts two or more cards into the same graveyard at the same time, the owner of those cards may arrange them in any order.")
        ruling("2008-10-01", "The last thing that happens to a resolving instant or sorcery spell is that it's put into its owner's graveyard. Example: You cast Wrath of God. All creatures on the battlefield are destroyed. You arrange all the cards put into your graveyard this way in any order you want. The other players in the game do the same to the cards that are put into their graveyards. Then you put Wrath of God into your graveyard, on top of the other cards.")
        ruling("2008-10-01", "Say you're the owner of both a permanent and an Aura that's attached to it. If both the permanent and the Aura are destroyed at the same time (by Akroma's Vengeance, for example), you decide the order they're put into your graveyard. If just the enchanted permanent is destroyed, it's put into your graveyard first. Then, after state-based actions are checked, the Aura (which is no longer attached to anything) is put into your graveyard on top of it.")
    }
}
