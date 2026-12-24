package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoneDancer = card("Bone Dancer") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks and isn't blocked, you may put the top creature card of defending " +
        "player's graveyard onto the battlefield under your control. If you do, this creature assigns no " +
        "combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, Player.DefendingPlayer, GameObjectFilter.Creature)
            val top = filter(creatures, CollectionFilter.LastAdded)
            ifNotEmpty(top) {
                run(Effects.May(
                    Effects.Pipeline {
                        run(Effects.PutOntoBattlefieldFromGraveyard(top.asTarget, underYourControl = true))
                        val taken = filter(top, GameObjectFilter.Any.currentlyIn(Zone.BATTLEFIELD))
                        ifNotEmpty(taken) {
                            run(Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self))
                        }
                    },
                    prompt = "Take the top creature card of defending player's graveyard instead of assigning combat damage?"
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/207bb4cd-4525-47e0-b412-0d0e29717d44.jpg?1783946737"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
        ruling("2008-04-01", "The “top” card of your graveyard is the card that was put there most recently.")
        ruling("2008-04-01", "Players may not rearrange the cards in their graveyards. This is a little-known rule because new cards that care about graveyard order haven’t been printed in years.")
        ruling("2008-04-01", "If an effect or rule puts two or more cards into the same graveyard at the same time, the owner of those cards may arrange them in any order.")
        ruling("2008-04-01", "The last thing that happens to a resolving instant or sorcery spell is that it’s put into its owner’s graveyard. —Example: You cast Wrath of God. All creatures on the battlefield are destroyed. You arrange all the cards put into your graveyard this way in any order you want. The other players in the game do the same to the cards that are put into their graveyards. Then you put Wrath of God into your graveyard, on top of the other cards.")
        ruling("2008-04-01", "Say you’re the owner of both a permanent and an Aura that’s attached to it. If both the permanent and the Aura are destroyed at the same time (by Akroma’s Vengeance, for example), you decide the order they’re put into your graveyard. If just the enchanted permanent is destroyed, it’s put into your graveyard first. Then, after state-based actions are checked, the Aura (which is no longer attached to anything) is put into your graveyard on top of it.")
    }
}
