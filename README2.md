When querying recommendations an argument of a userId has to be provided:
Query would look lke this 
{
  recommendations(userId: 1) {
    id
    # other user fields you need
  }
}


