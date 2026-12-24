package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val CirclingVultures = card("Circling Vultures") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bird"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "You may discard this card any time you could cast an instant.\n" +
        "At the beginning of your upkeep, sacrifice this creature unless you exile the top creature card " +
        "of your graveyard."

    keywords(Keyword.FLYING)

    flags(AbilityFlag.MAY_DISCARD_SELF)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            val top = filter(creatures, CollectionFilter.LastAdded)
            ifNotEmpty(top) {
                run(Effects.May(
                    Effects.Exile(top.asTarget, fromZone = Zone.GRAVEYARD),
                    otherwise = SacrificeSelfEffect,
                    prompt = "Exile the top creature card of your graveyard instead of sacrificing this creature?"
                ))
            } orElse {
                run(SacrificeSelfEffect)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Una Fricker"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8dae8e49-c2b6-4965-9249-49f93449d271.jpg?1783946736"
        ruling("2008-04-01", "The \"top\" card of your graveyard is the card that was put there most recently.")
        ruling("2008-04-01", "Players may not rearrange the cards in their graveyards. This is a little-known rule because new cards that care about graveyard order haven't been printed in years.")
        ruling("2008-04-01", "If an effect or rule puts two or more cards into the same graveyard at the same time, the owner of those cards may arrange them in any order.")
        ruling("2008-04-01", "The last thing that happens to a resolving instant or sorcery spell is that it's put into its owner's graveyard. —Example: You cast Wrath of God. All creatures on the battlefield are destroyed. You arrange all the cards put into your graveyard this way in any order you want. The other players in the game do the same to the cards that are put into their graveyards. Then you put Wrath of God into your graveyard, on top of the other cards.")
        ruling("2008-04-01", "Say you're the owner of both a permanent and an Aura that's attached to it. If both the permanent and the Aura are destroyed at the same time (by Akroma's Vengeance, for example), you decide the order they're put into your graveyard. If just the enchanted permanent is destroyed, it's put into your graveyard first. Then, after state-based actions are checked, the Aura (which is no longer attached to anything) is put into your graveyard on top of it.")
        ruling("2008-04-01", "When the ability resolves, you choose whether to sacrifice the creature or perform the other action. If you can't perform the other action, then you must sacrifice the creature.")
        ruling("2008-04-01", "If the creature is no longer on the battlefield when the ability resolves, you may still perform the action if you want.")
        ruling("2008-04-01", "Circling Vultures's discard ability is a static ability, not an activated ability. Although it acts like an activated ability that says \"Discard Circling Vultures: Nothing happens,\" it is not one and cards like Pithing Needle or Abeyance won't prevent you from being able to discard it.")
    }
}
