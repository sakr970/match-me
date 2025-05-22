When querying recommendations an argument of a userId has to be provided:
Query would look lke this 
{
  recommendations(userId: 1) {
    id
    # other user fields you need
  }
}



Explanation of how to use respondToRecommendation mutation. 
Example:
mutation {
  respondToRecommendation(
    userId: 1, 
    otherUserId: 2, 
    response: "ACCEPTED"
  ) {
    message
    connectionStatus
  }
}