package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MistmoonGriffin = card("Mistmoon Griffin") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature dies, exile it, then return the top creature card of your graveyard to the " +
        "battlefield."

    keywords(Keyword.FLYING)
    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Exile(EffectTarget.Self, fromZone = Zone.GRAVEYARD) then Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            val top = filter(creatures, CollectionFilter.LastAdded)
            move(top, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
        description = "When this creature dies, exile it, then return the top creature card of your graveyard to the battlefield."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "David A. Cherry"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ec71a29-19db-4747-8276-7fd4d563d4df.jpg?1783946746"
        ruling("2008-04-01", "If an effect or rule puts two or more cards into the same graveyard at the same time, the owner of those cards may arrange them in any order.")
        ruling("2008-04-01", "The \"top\" card of your graveyard is the card that was put there most recently.")
        ruling("2008-04-01", "Players may not rearrange the cards in their graveyards. This is a little-known rule because new cards that care about graveyard order haven't been printed in years.")
        ruling("2008-04-01", "If you control Mistmoon Griffin when it goes to the graveyard, you exile the Griffin and return the top creature card from your graveyard to the battlefield. It doesn't matter whose graveyard the Griffin goes to.")
        ruling("2008-04-01", "The last thing that happens to a resolving instant or sorcery spell is that it's put into its owner's graveyard. —Example: You cast Wrath of God. All creatures on the battlefield are destroyed. You arrange all the cards put into your graveyard this way in any order you want. The other players in the game do the same to the cards that are put into their graveyards. Then you put Wrath of God into your graveyard, on top of the other cards.")
        ruling("2008-04-01", "Say you're the owner of both a permanent and an Aura that's attached to it. If both the permanent and the Aura are destroyed at the same time (by Akroma's Vengeance, for example), you decide the order they're put into your graveyard. If just the enchanted permanent is destroyed, it's put into your graveyard first. Then, after state-based actions are checked, the Aura (which is no longer attached to anything) is put into your graveyard on top of it.")
        ruling("2004-10-04", "You still put the top creature card from your graveyard onto the battlefield even if this card is not in your graveyard when the triggered ability resolves.")
    }
}
